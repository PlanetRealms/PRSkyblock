package com.planetrealms.skyblock.planet.border;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.upgrade.gui.PlanetRegionUnlockGUI;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.PlanetInstanceRequirementContext;
import com.planetrealms.toolkit.entity.PacketItemDisplay;
import com.planetrealms.toolkit.entity.PacketTextDisplay;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Packet-only border panels shared between nearby viewers, plus per-viewer
 * region labels. Only members receive a Bukkit Interaction for opening the GUI.
 * All entity and packet work runs on the main thread.
 */
@NotNullByDefault
public final class PlanetBorderEffects implements Listener {
    private static final int UPDATE_TICKS = 5;
    private static final int UNLOCK_ANIMATION_TICKS = 32;
    private static final int INCOMING_PANEL_START_DELAY = 2;
    private static final double MAX_INCOMING_TRAVEL = 4.0;
    private static final double MAX_REUSE_DISTANCE = 7.0;
    private static final int TEXT_UPDATE_TICKS = 20;
    private static final int STATIONARY_REFRESH_TICKS = 40;
    private static final int IDLE_RETENTION_TICKS = 40;

    private static final int ENTER_RADIUS = 23;
    private static final int EXIT_RADIUS = 28;
    private static final int MAX_RUNS_PER_PLAYER = 32;
    private static final int MAX_ACTIVE_PANELS = 192;
    private static final double RETAINED_RUN_PRIORITY = 20.0;
    private static final double MOVE_REFRESH_SQUARED = 0.25;

    private static final double PANEL_HEIGHT = 6.0;
    private static final float PANEL_DEPTH = 1.0f;

    private static final double MARKER_ENTER_RADIUS = 24.0;
    private static final double MARKER_EXIT_RADIUS = 28.0;
    private static final double MARKER_FRONT_OFFSET = 0.75;
    private static final float MARKER_TEXT_SCALE = 1.45f;
    private static final Color MARKER_TEXT_BACKGROUND = Color.fromARGB(218, 12, 16, 25);
    private static final double MARKER_INTERACTION_Y = 0.6;
    private static final double MARKER_TEXT_Y = 1.1;
    private static final double MARKER_MOVE_SQUARED = 0.15 * 0.15;

    private final PlanetInstance planet;
    private final ItemStack panelItem;
    private final Map<Long, List<Integer>> runsByChunk = new HashMap<>();
    private final Map<PanelKey, ActivePanel> panels = new HashMap<>();
    private final Map<String, RegionBorder> regionBorders = new HashMap<>();
    private final Map<String, RegionText> regionTexts = new HashMap<>();
    private final Map<UUID, Viewer> viewers = new HashMap<>();

    private List<PlanetBorderOutline.Segment> runs;
    private Set<String> unlockedSnapshot = Set.of();
    private @Nullable TaskContext task;
    private @Nullable TaskContext borderTransition;
    private @Nullable TaskContext incomingStartTask;
    private final Map<PanelKey, ActivePanel> incomingPanels = new HashMap<>();
    private long tickCount;
    private boolean packetFailureLogged;

    public PlanetBorderEffects(PlanetInstance planet) {
        this.planet = planet;
        this.panelItem = this.createPanelItem();
        this.indexBorder();
    }

    public void start() {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_sync", this::start);
            return;
        }
        if (this.task != null) return;

        this.indexRegions();
        Bukkit.getPluginManager().registerEvents(this, INSTANCE);
        this.task = this.planet.getPlanetScheduler().schedule(
                "planet_border_update", Tasks.timer(INSTANCE, 0L, UPDATE_TICKS, _ -> this.tick()));
    }

    /**
     * Animate an unlock without throwing away every packet entity. The actual
     * planet border has already changed; only the visual outline is delayed.
     * Unchanged panels keep their IDs, nearby parallel panels move/resize,
     * while panels without a target are replaced in the same tick. Only one
     * representation of each changed section remains visible: incoming panels
     * slide into place without overlapping outgoing panels.
     */
    public void animateBorder() {
        if (!Bukkit.isPrimaryThread())
            throw new IllegalStateException("Border animations must start on the primary thread");
        if (this.task == null || this.borderTransition != null || this.panels.isEmpty()) {
            this.refreshBorder();
            return;
        }

        final List<PlanetBorderOutline.Segment> nextRuns =
                this.planet.getBorder().getOutline().getSegments();
        final Map<Integer, Integer> matches = matchRuns(this.runs, nextRuns);
        this.unlockedSnapshot = Set.copyOf(this.planet.getPlanetData().getUnlockedRegions());

        // These GUI markers refer to the old progression state.
        for (final Viewer viewer : this.viewers.values())
            this.clearMarkers(viewer);
        this.regionBorders.clear();
        this.regionTexts.clear();

        try {
            // Replace unmatched geometry in the SAME tick. Keeping both old
            // and new walls for the full transition renders several layers
            // of large translucent panels on top of each other.
            final Iterator<Map.Entry<PanelKey, ActivePanel>> iterator =
                    this.panels.entrySet().iterator();
            while (iterator.hasNext()) {
                final var entry = iterator.next();
                final PanelKey key = entry.getKey();
                final ActivePanel panel = entry.getValue();
                final PlanetBorderOutline.Segment old = this.runs.get(key.runIndex());
                final Integer targetIndex = matches.get(key.runIndex());
                final PlanetBorderOutline.Segment target =
                        targetIndex == null ? null : nextRuns.get(targetIndex);
                if (target == null || !canReuse(panel, old, target)) {
                    // Retire it now, not after the animation. Its replacement
                    // will start moving this tick, without rendering both.
                    for (final UUID id : panel.viewers) {
                        final Player player = Bukkit.getPlayer(id);
                        if (player != null && player.isOnline()) this.hidePanel(panel, player);
                        final Viewer viewer = this.viewers.get(id);
                        if (viewer != null) viewer.visible.remove(key);
                    }
                    iterator.remove();
                    continue;
                }
                if (old.equals(target)) continue;

                final PanelGeometry geometry = geometryAt(target, panel.display.getLocation());
                final List<Player> recipients = new ArrayList<>();
                for (final UUID id : panel.viewers) {
                    final Player viewer = Bukkit.getPlayer(id);
                    if (viewer != null && viewer.isOnline()
                            && viewer.getWorld() == this.planet.getWorldInstance().getBukkitWorld())
                        recipients.add(viewer);
                }
                panel.display.updateTransformation(recipients, geometry.translation(),
                        geometry.rotation(), geometry.scale(), geometry.width(),
                        geometry.height(), UNLOCK_ANIMATION_TICKS);
            }
            this.prepareIncomingPanels(nextRuns, matches);
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
            this.refreshBorder();
            return;
        }

        // Let the client render the initial incoming displays before sending
        // their final transform; a spawn and animation in the same tick snaps.
        this.incomingStartTask = this.planet.getPlanetScheduler().schedule(
                "planet_border_incoming_start",
                Tasks.later(INSTANCE, INCOMING_PANEL_START_DELAY, _ -> this.startIncomingMovement()));
        this.borderTransition = this.planet.getPlanetScheduler().schedule(
                "planet_border_transition", Tasks.later(INSTANCE, UNLOCK_ANIMATION_TICKS,
                        _ -> this.finishBorderAnimation(nextRuns, matches)));
    }

    /**
     * Create only the missing panels of the target outline after unmatched
     * old panels have been removed. The short inward offset makes them glide
     * outward, without piling up distant panels on the previous boundary.
     */
    private void prepareIncomingPanels(List<PlanetBorderOutline.Segment> nextRuns,
                                       Map<Integer, Integer> matches) {
        final World world = this.planet.getWorldInstance().getBukkitWorld();
        final Set<PanelKey> reusable = new HashSet<>();
        for (final var entry : this.panels.entrySet()) {
            final Integer nextIndex = matches.get(entry.getKey().runIndex());
            if (nextIndex != null && canReuse(entry.getValue(),
                    this.runs.get(entry.getKey().runIndex()), nextRuns.get(nextIndex)))
                reusable.add(new PanelKey(nextIndex, entry.getKey().band()));
        }

        final Map<Integer, PlanetBorderOutline.Point> starts = new HashMap<>();
        for (final Player player : world.getPlayers()) {
            final Viewer viewer = this.viewers.get(player.getUniqueId());
            if (viewer == null) continue;

            // Reused panels are already visible and consume the usual visual
            // budget. Don't select another 32 incoming runs on top of them.
            final Set<Integer> retainedRuns = new HashSet<>();
            for (final PanelKey visible : viewer.visible) {
                final Integer mapped = matches.get(visible.runIndex());
                if (mapped != null) retainedRuns.add(mapped);
            }
            final int availableRuns = MAX_RUNS_PER_PLAYER - retainedRuns.size();
            if (availableRuns <= 0) continue;

            final Location location = player.getLocation();
            final int centerBand = (int) Math.floor(location.getY() / PANEL_HEIGHT);
            final int otherBand = location.getY() - centerBand * PANEL_HEIGHT < PANEL_HEIGHT / 2
                    ? centerBand - 1 : centerBand + 1;
            final List<Integer> candidates = new ArrayList<>();
            final Map<Integer, Double> distances = new HashMap<>();

            for (int index = 0; index < nextRuns.size(); index++) {
                final var run = nextRuns.get(index);
                final var start = starts.computeIfAbsent(index,
                        i -> incomingStart(nextRuns.get(i), this.runs));
                final double dx = start.x() - location.getX();
                final double dz = start.z() - location.getZ();
                final double distance = Math.min(run.distanceSquared(location), dx * dx + dz * dz);
                if (distance > ENTER_RADIUS * ENTER_RADIUS) continue;
                candidates.add(index);
                distances.put(index, distance);
            }

            candidates.sort(Comparator.comparingDouble(distances::get));
            for (int i = 0; i < Math.min(candidates.size(), availableRuns); i++) {
                final int index = candidates.get(i);
                for (final int band : new int[]{centerBand, otherBand}) {
                    if ((band + 1) * PANEL_HEIGHT <= world.getMinHeight()
                            || band * PANEL_HEIGHT >= world.getMaxHeight())
                        continue;
                    final PanelKey key = new PanelKey(index, band);
                    if (reusable.contains(key)) continue;

                    ActivePanel panel = this.incomingPanels.get(key);
                    if (panel == null) {
                        if (this.panels.size() + this.incomingPanels.size()
                                >= MAX_ACTIVE_PANELS)
                            continue;
                        panel = this.createIncomingPanel(world, nextRuns.get(index),
                                band, starts.get(index));
                        if (panel == null) continue;
                        this.incomingPanels.put(key, panel);
                    }
                    if (panel.viewers.contains(player.getUniqueId())) continue;
                    try {
                        panel.display.show(player);
                        panel.viewers.add(player.getUniqueId());
                    } catch (RuntimeException exception) {
                        this.hidePanel(panel, player);
                        this.logPacketFailure(exception);
                    }
                }
            }
        }
    }

    private static PlanetBorderOutline.Point incomingStart(
            PlanetBorderOutline.Segment target, List<PlanetBorderOutline.Segment> oldRuns) {
        final double targetX = (target.startX() + target.endX()) / 2;
        final double targetZ = (target.startZ() + target.endZ()) / 2;
        double closestX = targetX;
        double closestZ = targetZ;
        double closestDistance = Double.POSITIVE_INFINITY;

        for (final var old : oldRuns) {
            final double dx = old.endX() - old.startX();
            final double dz = old.endZ() - old.startZ();
            final double t = Math.clamp(
                    ((targetX - old.startX()) * dx + (targetZ - old.startZ()) * dz)
                            / (dx * dx + dz * dz), 0.0, 1.0);
            final double x = old.startX() + t * dx;
            final double z = old.startZ() + t * dz;
            final double distance = Math.pow(targetX - x, 2) + Math.pow(targetZ - z, 2);
            if (distance >= closestDistance) continue;
            closestDistance = distance;
            closestX = x;
            closestZ = z;
        }
        final double displacement = Math.sqrt(closestDistance);
        final double factor = displacement > MAX_INCOMING_TRAVEL
                ? MAX_INCOMING_TRAVEL / displacement : 1.0;
        return new PlanetBorderOutline.Point(
                targetX + (closestX - targetX) * factor,
                targetZ + (closestZ - targetZ) * factor);
    }

    private @Nullable ActivePanel createIncomingPanel(
            World world, PlanetBorderOutline.Segment target, int band,
            PlanetBorderOutline.Point start) {
        final double endX = (target.startX() + target.endX()) / 2;
        final double endZ = (target.startZ() + target.endZ()) / 2;
        double x = start.x();
        double z = start.z();
        if (!world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4)) {
            x = endX;
            z = endZ;
            if (!world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4))
                return null;
        }

        final float yaw = (float) -Math.atan2(target.endZ() - target.startZ(),
                target.endX() - target.startX());
        final Quaternionf rotation = new Quaternionf().rotationY(yaw);
        final float length = (float) target.length();
        final float bounds = (float) (2 * (length
                + Math.max(Math.hypot(start.x() - x, start.z() - z),
                        Math.hypot(endX - x, endZ - z))) + 2);
        final PacketItemDisplay display = new PacketItemDisplay(
                new Location(world, x, band * PANEL_HEIGHT + PANEL_HEIGHT / 2, z),
                this.panelItem,
                new Vector3f((float) (start.x() - x), 0, (float) (start.z() - z)),
                rotation,
                new Vector3f(length, (float) PANEL_HEIGHT, PANEL_DEPTH),
                bounds, (float) PANEL_HEIGHT + 1);
        final PanelGeometry destination = new PanelGeometry(
                new Vector3f((float) (endX - x), 0, (float) (endZ - z)),
                rotation, new Vector3f(length, (float) PANEL_HEIGHT, PANEL_DEPTH),
                bounds, (float) PANEL_HEIGHT + 1);
        return new ActivePanel(display, destination);
    }

    private void startIncomingMovement() {
        this.incomingStartTask = null;
        if (this.borderTransition == null) return;
        for (final ActivePanel panel : this.incomingPanels.values()) {
            if (panel.destination == null) continue;
            final List<Player> recipients = new ArrayList<>();
            for (final UUID id : panel.viewers) {
                final Player player = Bukkit.getPlayer(id);
                if (player != null && player.isOnline()
                        && player.getWorld() == this.planet.getWorldInstance().getBukkitWorld())
                    recipients.add(player);
            }
            // Also update panels with no viewers. They may be reused after
            // the transition, so their cached metadata must be at the target.
            final PanelGeometry geometry = panel.destination;
            try {
                panel.display.updateTransformation(recipients, geometry.translation(),
                        geometry.rotation(), geometry.scale(), geometry.width(),
                        geometry.height(), UNLOCK_ANIMATION_TICKS - INCOMING_PANEL_START_DELAY);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                // Never retain a display whose cached final transform failed.
                this.refreshBorder();
                return;
            }
        }
    }

    private void finishBorderAnimation(List<PlanetBorderOutline.Segment> nextRuns,
                                       Map<Integer, Integer> matches) {
        this.borderTransition = null;
        if (this.task == null) return;
        if (!this.unlockedSnapshot.equals(this.planet.getPlanetData().getUnlockedRegions())) {
            this.refreshBorder();
            return;
        }

        final Map<PanelKey, ActivePanel> retained = new HashMap<>();
        final Map<PanelKey, PanelKey> migratedKeys = new HashMap<>();
        for (final var entry : this.panels.entrySet()) {
            final PanelKey oldKey = entry.getKey();
            final ActivePanel panel = entry.getValue();
            final Integer targetIndex = matches.get(oldKey.runIndex());
            final PlanetBorderOutline.Segment target =
                    targetIndex == null ? null : nextRuns.get(targetIndex);
            if (target != null && canReuse(panel, this.runs.get(oldKey.runIndex()), target)) {
                final PanelKey newKey = new PanelKey(targetIndex, oldKey.band());
                retained.put(newKey, panel);
                migratedKeys.put(oldKey, newKey);
            } else {
                for (final UUID id : panel.viewers) {
                    final Player player = Bukkit.getPlayer(id);
                    if (player != null && player.isOnline()) this.hidePanel(panel, player);
                }
            }
        }

        for (final Viewer viewer : this.viewers.values()) {
            final Set<PanelKey> migrated = new HashSet<>();
            for (final PanelKey key : viewer.visible) {
                final PanelKey next = migratedKeys.get(key);
                if (next != null) migrated.add(next);
            }
            viewer.visible.clear();
            viewer.visible.addAll(migrated);
            viewer.selectedRuns.clear();
            viewer.lastRefresh = Long.MIN_VALUE;
        }

        // Incoming displays already replaced obsolete segments at the start
        // of the transition. Adopt them without a second spawn.
        for (final var entry : this.incomingPanels.entrySet()) {
            final PanelKey key = entry.getKey();
            final ActivePanel panel = entry.getValue();
            if (retained.putIfAbsent(key, panel) != null) {
                for (final UUID id : panel.viewers) {
                    final Player player = Bukkit.getPlayer(id);
                    if (player != null && player.isOnline()) this.hidePanel(panel, player);
                }
                continue;
            }
            panel.destination = null;
            for (final UUID id : panel.viewers) {
                final Viewer viewer = this.viewers.get(id);
                if (viewer != null) viewer.visible.add(key);
            }
        }
        this.incomingPanels.clear();

        this.panels.clear();
        this.panels.putAll(retained);
        this.indexBorder();
        this.indexRegions();
    }

    /** Prefer exact matches; then reuse only short, nearly parallel moves. */
    private static Map<Integer, Integer> matchRuns(
            List<PlanetBorderOutline.Segment> previous,
            List<PlanetBorderOutline.Segment> next
    ) {
        final Map<Integer, Integer> result = new HashMap<>();
        final Set<Integer> claimed = new HashSet<>();

        for (int oldIndex = 0; oldIndex < previous.size(); oldIndex++) {
            for (int newIndex = 0; newIndex < next.size(); newIndex++) {
                if (claimed.contains(newIndex) || !previous.get(oldIndex).equals(next.get(newIndex)))
                    continue;
                result.put(oldIndex, newIndex);
                claimed.add(newIndex);
                break;
            }
        }

        for (int oldIndex = 0; oldIndex < previous.size(); oldIndex++) {
            if (result.containsKey(oldIndex)) continue;
            final var from = previous.get(oldIndex);
            final double fromX = (from.startX() + from.endX()) / 2;
            final double fromZ = (from.startZ() + from.endZ()) / 2;
            final double fromLength = from.length();
            double best = MAX_REUSE_DISTANCE * MAX_REUSE_DISTANCE;
            int chosen = -1;

            for (int newIndex = 0; newIndex < next.size(); newIndex++) {
                if (claimed.contains(newIndex)) continue;
                final var to = next.get(newIndex);
                final double toX = (to.startX() + to.endX()) / 2;
                final double toZ = (to.startZ() + to.endZ()) / 2;
                final double distance = Math.pow(fromX - toX, 2) + Math.pow(fromZ - toZ, 2);
                if (distance >= best
                        || ((int) Math.floor(fromX) >> 4) != ((int) Math.floor(toX) >> 4)
                        || ((int) Math.floor(fromZ) >> 4) != ((int) Math.floor(toZ) >> 4))
                    continue;

                final double ratio = to.length() / fromLength;
                if (ratio < 0.5 || ratio > 2.0) continue;
                final double parallel = ((from.endX() - from.startX()) * (to.endX() - to.startX())
                        + (from.endZ() - from.startZ()) * (to.endZ() - to.startZ()))
                        / (fromLength * to.length());
                if (parallel < 0.92) continue;
                best = distance;
                chosen = newIndex;
            }
            if (chosen >= 0) {
                result.put(oldIndex, chosen);
                claimed.add(chosen);
            }
        }
        return result;
    }

    private static boolean canReuse(ActivePanel panel, PlanetBorderOutline.Segment old,
                                    PlanetBorderOutline.Segment target) {
        if (old.equals(target)) return true;
        final Location origin = panel.display.getLocation();
        final double centerX = (target.startX() + target.endX()) / 2;
        final double centerZ = (target.startZ() + target.endZ()) / 2;
        return ((int) Math.floor(centerX) >> 4) == origin.getBlockX() >> 4
                && ((int) Math.floor(centerZ) >> 4) == origin.getBlockZ() >> 4
                && Math.hypot(centerX - origin.getX(), centerZ - origin.getZ()) <= MAX_REUSE_DISTANCE;
    }

    private static PanelGeometry geometryAt(PlanetBorderOutline.Segment run, Location origin) {
        final double x = (run.startX() + run.endX()) / 2;
        final double z = (run.startZ() + run.endZ()) / 2;
        final float yaw = (float) -Math.atan2(run.endZ() - run.startZ(),
                run.endX() - run.startX());
        final float width = (float) (2 * (run.length()
                + Math.hypot(x - origin.getX(), z - origin.getZ())) + 2);
        return new PanelGeometry(
                new Vector3f((float) (x - origin.getX()), 0, (float) (z - origin.getZ())),
                new Quaternionf().rotationY(yaw),
                new Vector3f((float) run.length(), (float) PANEL_HEIGHT, PANEL_DEPTH),
                width, (float) PANEL_HEIGHT + 1);
    }

    public void refreshBorder() {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_refresh", this::refreshBorder);
            return;
        }
        this.stop();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_stop", this::stop);
            return;
        }
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }
        if (this.borderTransition != null) {
            this.borderTransition.cancel();
            this.borderTransition = null;
        }
        if (this.incomingStartTask != null) {
            this.incomingStartTask.cancel();
            this.incomingStartTask = null;
        }
        HandlerList.unregisterAll(this);

        for (final Viewer viewer : this.viewers.values()) {
            final Player player = Bukkit.getPlayer(viewer.playerId);
            if (player != null && player.isOnline()) {
                for (final PanelKey key : viewer.visible) {
                    final ActivePanel panel = this.panels.get(key);
                    if (panel != null) this.hidePanel(panel, player);
                }
            }
            this.clearMarkers(viewer);
        }
        for (final ActivePanel panel : this.incomingPanels.values()) {
            for (final UUID id : panel.viewers) {
                final Player player = Bukkit.getPlayer(id);
                if (player != null && player.isOnline()) this.hidePanel(panel, player);
            }
        }
        this.incomingPanels.clear();
        this.viewers.clear();
        this.panels.clear();
        this.regionBorders.clear();
        this.regionTexts.clear();
        this.unlockedSnapshot = Set.of();
    }

    private void scheduleSync(String name, Runnable action) {
        this.planet.getPlanetScheduler().schedule(name, Tasks.sync(INSTANCE, _ -> action.run()));
    }

    private ItemStack createPanelItem() {
        final ItemStack item = new ItemStack(Material.PAPER);
        final ItemMeta meta = item.getItemMeta();
        meta.setItemModel(this.planet.getPlanetData().getPlanetConfig().borderItemModel());
        item.setItemMeta(meta);
        return item;
    }

    private void tick() {
        // Keep the initial and incoming panels visible while the client animates.
        // Collision already uses the new border. Resume selection on completion.
        if (this.borderTransition != null) {
            this.tickCount += UPDATE_TICKS;
            return;
        }
        if (!this.unlockedSnapshot.equals(this.planet.getPlanetData().getUnlockedRegions())) {
            // A remote unlock/lock may change the saved regions without directly
            // refreshing this instance's border.
            this.planet.setBorder();
            return;
        }

        this.tickCount += UPDATE_TICKS;
        if (this.tickCount % TEXT_UPDATE_TICKS == 0)
            this.refreshTexts();
        this.panels.entrySet().removeIf(entry -> entry.getValue().viewers.isEmpty()
                && this.tickCount - entry.getValue().emptySince >= IDLE_RETENTION_TICKS);

        final var members = this.planet.getPlanetData().getMembersUUIDs(true);
        for (final Player player : this.planet.getWorldInstance().getBukkitWorld().getPlayers()) {
            final Viewer viewer = this.viewers.computeIfAbsent(player.getUniqueId(), Viewer::new);
            viewer.seenAt = this.tickCount;
            this.updatePlayer(player, viewer, members.contains(player.getUniqueId()));
        }

        final Iterator<Viewer> iterator = this.viewers.values().iterator();
        while (iterator.hasNext()) {
            final Viewer viewer = iterator.next();
            if (viewer.seenAt == this.tickCount) continue;

            final Player player = Bukkit.getPlayer(viewer.playerId);
            for (final PanelKey key : viewer.visible)
                this.releasePanel(player, viewer.playerId, key);
            this.clearMarkers(viewer);
            iterator.remove();
        }
    }

    private void updatePlayer(Player player, Viewer viewer, boolean member) {
        final Location location = player.getLocation();
        this.updateMarkers(player, viewer, location, member);

        final int centerBand = (int) Math.floor(location.getY() / PANEL_HEIGHT);
        final double yInBand = location.getY() - centerBand * PANEL_HEIGHT;
        int nextBand = yInBand < PANEL_HEIGHT / 2 ? centerBand - 1 : centerBand + 1;

        // Small hysteresis avoids swapping the neighboring slice during jumps.
        if (viewer.centerBand == centerBand) {
            if (viewer.otherBand == centerBand - 1 && yInBand < PANEL_HEIGHT / 2 + 0.5)
                nextBand = centerBand - 1;
            else if (viewer.otherBand == centerBand + 1 && yInBand > PANEL_HEIGHT / 2 - 0.5)
                nextBand = centerBand + 1;
        }

        final double dx = location.getX() - viewer.lastX;
        final double dz = location.getZ() - viewer.lastZ;
        if (viewer.lastRefresh != Long.MIN_VALUE
                && dx * dx + dz * dz < MOVE_REFRESH_SQUARED
                && viewer.centerBand == centerBand && viewer.otherBand == nextBand
                && this.tickCount - viewer.lastRefresh < STATIONARY_REFRESH_TICKS)
            return;

        viewer.lastX = location.getX();
        viewer.lastZ = location.getZ();
        viewer.centerBand = centerBand;
        viewer.otherBand = nextBand;
        viewer.lastRefresh = this.tickCount;

        final List<Integer> candidates = this.nearbyRuns(location);
        candidates.removeIf(index -> this.runs.get(index).distanceSquared(location)
                > (viewer.selectedRuns.contains(index)
                    ? EXIT_RADIUS * EXIT_RADIUS : ENTER_RADIUS * ENTER_RADIUS));
        candidates.sort(Comparator.comparingDouble(index -> this.runs.get(index).distanceSquared(location)
                - (viewer.selectedRuns.contains(index) ? RETAINED_RUN_PRIORITY : 0)));

        final Set<PanelKey> wanted = new HashSet<>();
        final World world = player.getWorld();
        for (int i = 0; i < Math.min(candidates.size(), MAX_RUNS_PER_PLAYER); i++) {
            final int run = candidates.get(i);
            for (int slice = 0; slice < 2; slice++) {
                final int band = slice == 0 ? centerBand : nextBand;
                final double bottom = band * PANEL_HEIGHT;
                if (bottom + PANEL_HEIGHT > world.getMinHeight() && bottom < world.getMaxHeight())
                    wanted.add(new PanelKey(run, band));
            }
        }

        final Iterator<PanelKey> iterator = viewer.visible.iterator();
        while (iterator.hasNext()) {
            final PanelKey key = iterator.next();
            if (wanted.contains(key)) continue;
            this.releasePanel(player, viewer.playerId, key);
            iterator.remove();
        }

        for (final PanelKey key : wanted) {
            if (viewer.visible.contains(key)) continue;
            final ActivePanel panel = this.obtainPanel(world, key);
            if (panel == null) continue;
            try {
                panel.display.show(player);
                panel.viewers.add(viewer.playerId);
                panel.emptySince = Long.MIN_VALUE;
                viewer.visible.add(key);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                // A partially delivered spawn must not remain client-side.
                this.hidePanel(panel, player);
                panel.viewers.remove(viewer.playerId);
                viewer.visible.remove(key);
                // Other viewers may still be using this shared panel.
                if (panel.viewers.isEmpty()) this.panels.remove(key);
            }
        }

        viewer.selectedRuns.clear();
        for (final PanelKey key : viewer.visible)
            viewer.selectedRuns.add(key.runIndex());
    }

    private @Nullable ActivePanel obtainPanel(World world, PanelKey key) {
        ActivePanel panel = this.panels.get(key);
        if (panel != null) return panel;
        if (this.panels.size() >= MAX_ACTIVE_PANELS) {
            this.panels.entrySet().removeIf(entry -> entry.getValue().viewers.isEmpty());
            if (this.panels.size() >= MAX_ACTIVE_PANELS) return null;
        }
        try {
            panel = this.createPanel(world, key);
            if (panel != null) this.panels.put(key, panel);
            return panel;
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
            return null;
        }
    }

    private void releasePanel(@Nullable Player player, UUID playerId, PanelKey key) {
        final ActivePanel panel = this.panels.get(key);
        if (panel == null) return;
        if (player != null && player.isOnline()
                && player.getWorld().equals(this.planet.getWorldInstance().getBukkitWorld()))
            this.hidePanel(panel, player);
        panel.viewers.remove(playerId);
        if (panel.viewers.isEmpty()) panel.emptySince = this.tickCount;
    }

    private void hidePanel(ActivePanel panel, Player player) {
        try {
            panel.display.hide(player);
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
        }
    }

    private @Nullable ActivePanel createPanel(World world, PanelKey key) {
        final PlanetBorderOutline.Segment run = this.runs.get(key.runIndex());
        final double centerX = (run.startX() + run.endX()) / 2;
        final double centerZ = (run.startZ() + run.endZ()) / 2;
        double x = centerX;
        double z = centerZ;
        boolean centered = true;

        if (!world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4)) {
            if (world.isChunkLoaded((int) Math.floor(run.startX()) >> 4,
                    (int) Math.floor(run.startZ()) >> 4)) {
                x = run.startX();
                z = run.startZ();
            } else if (world.isChunkLoaded((int) Math.floor(run.endX()) >> 4,
                    (int) Math.floor(run.endZ()) >> 4)) {
                x = run.endX();
                z = run.endZ();
            } else return null;
            centered = false;
        }

        final float yaw = (float) -Math.atan2(run.endZ() - run.startZ(), run.endX() - run.startX());
        final Vector3f translation = new Vector3f((float) (centerX - x), 0, (float) (centerZ - z));
        final Quaternionf rotation = new Quaternionf().rotationY(yaw);
        final float width = (float) (run.length() * (centered ? 1 : 2) + 1);
        final float height = (float) PANEL_HEIGHT + 1;
        final PacketItemDisplay display = new PacketItemDisplay(
                new Location(world, x, key.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2, z),
                this.panelItem, translation, rotation,
                new Vector3f((float) run.length(), (float) PANEL_HEIGHT, PANEL_DEPTH),
                width, height
        );
        return new ActivePanel(display);
    }

    private void indexBorder() {
        this.runs = this.planet.getBorder().getOutline().getSegments();
        this.runsByChunk.clear();
        for (int index = 0; index < this.runs.size(); index++) {
            final var run = this.runs.get(index);
            final int minX = (int) Math.floor(Math.min(run.startX(), run.endX())) >> 4;
            final int maxX = (int) Math.floor(Math.max(run.startX(), run.endX())) >> 4;
            final int minZ = (int) Math.floor(Math.min(run.startZ(), run.endZ())) >> 4;
            final int maxZ = (int) Math.floor(Math.max(run.startZ(), run.endZ())) >> 4;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++)
                    this.runsByChunk.computeIfAbsent(chunkKey(x, z), _ -> new ArrayList<>()).add(index);
            }
        }
    }

    private List<Integer> nearbyRuns(Location location) {
        final Set<Integer> indices = new HashSet<>();
        final int x = location.getBlockX();
        final int z = location.getBlockZ();
        for (int cx = (x - EXIT_RADIUS) >> 4; cx <= (x + EXIT_RADIUS) >> 4; cx++) {
            for (int cz = (z - EXIT_RADIUS) >> 4; cz <= (z + EXIT_RADIUS) >> 4; cz++)
                indices.addAll(this.runsByChunk.getOrDefault(chunkKey(cx, cz), List.of()));
        }
        return new ArrayList<>(indices);
    }

    @EventHandler
    public void onPlayerChunkLoad(PlayerChunkLoadEvent event) {
        this.handleClientChunk(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
    }

    @EventHandler
    public void onPlayerChunkUnload(PlayerChunkUnloadEvent event) {
        this.handleClientChunk(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
    }

    private void handleClientChunk(Player player, int chunkX, int chunkZ) {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_client_chunk",
                    () -> this.invalidateClientChunk(player, chunkX, chunkZ));
            return;
        }
        this.invalidateClientChunk(player, chunkX, chunkZ);
    }

    private void invalidateClientChunk(Player player, int chunkX, int chunkZ) {
        if (player.getWorld() != this.planet.getWorldInstance().getBukkitWorld()) return;
        final Viewer viewer = this.viewers.get(player.getUniqueId());
        if (viewer == null) return;

        boolean changed = false;
        final Iterator<PanelKey> iterator = viewer.visible.iterator();
        while (iterator.hasNext()) {
            final PanelKey key = iterator.next();
            final ActivePanel panel = this.panels.get(key);
            if (panel == null || !panel.display.isInChunk(chunkX, chunkZ)) continue;
            iterator.remove();
            panel.viewers.remove(player.getUniqueId());
            if (panel.viewers.isEmpty()) panel.emptySince = this.tickCount;
            changed = true;
        }
        if (changed) viewer.lastRefresh = Long.MIN_VALUE;

        // A client chunk unload also destroys any in-flight new border panel
        // anchored there. Do not migrate such a panel into viewer.visible.
        for (final ActivePanel panel : this.incomingPanels.values())
            if (panel.display.isInChunk(chunkX, chunkZ))
                panel.viewers.remove(player.getUniqueId());

        for (final String id : List.copyOf(viewer.markers.keySet())) {
            final RegionMarker marker = viewer.markers.get(id);
            if (marker != null && marker.text.isInChunk(chunkX, chunkZ))
                this.removeMarker(viewer, id);
        }
    }

    private void indexRegions() {
        this.regionBorders.clear();
        this.regionTexts.clear();
        final var data = this.planet.getPlanetData();
        this.unlockedSnapshot = Set.copyOf(data.getUnlockedRegions());
        final var config = data.getPlanetConfig().regionsConfig();

        for (final PlanetRegionConfig locked : config.getRegions().values()) {
            if (!config.canUnlock(this.unlockedSnapshot, locked.id())) continue;
            final Set<Long> targetCells = locked.border().getCells();
            final Map<Long, List<BoundaryPoint>> edges = new HashMap<>();

            for (final String ownedId : this.unlockedSnapshot) {
                final PlanetRegionConfig owned = config.getRegions().get(ownedId);
                if (owned == null || !owned.unlocksRegions().contains(locked.id())) continue;
                for (final long cell : owned.border().getCells()) {
                    final int x = PlanetBorder.x(cell);
                    final int z = PlanetBorder.z(cell);
                    if (targetCells.contains(PlanetBorder.key(x + 1, z)))
                        addEdge(edges, new BoundaryPoint(x + 1, z + 0.5, -1, 0));
                    if (targetCells.contains(PlanetBorder.key(x - 1, z)))
                        addEdge(edges, new BoundaryPoint(x, z + 0.5, 1, 0));
                    if (targetCells.contains(PlanetBorder.key(x, z + 1)))
                        addEdge(edges, new BoundaryPoint(x + 0.5, z + 1, 0, -1));
                    if (targetCells.contains(PlanetBorder.key(x, z - 1)))
                        addEdge(edges, new BoundaryPoint(x + 0.5, z, 0, 1));
                }
            }
            if (!edges.isEmpty()) this.regionBorders.put(locked.id(), new RegionBorder(locked, edges));
        }
        this.refreshTexts();
    }

    private static void addEdge(Map<Long, List<BoundaryPoint>> edges, BoundaryPoint point) {
        final long key = chunkKey((int) Math.floor(point.x()) >> 4, (int) Math.floor(point.z()) >> 4);
        edges.computeIfAbsent(key, _ -> new ArrayList<>()).add(point);
    }

    private void refreshTexts() {
        if (this.regionBorders.isEmpty()) return;
        final var context = new PlanetInstanceRequirementContext(this.planet);
        for (final var entry : this.regionBorders.entrySet()) {
            final PlanetRegionConfig region = entry.getValue().region;
            final List<Requirement> requirements = region.requirements().stream()
                    .map(r -> (Requirement) r.requirement()).toList();
            final TagResolver[] parsed = RequirementUtils.parseRequirementPlaceholders(requirements, context)
                    .toArray(TagResolver[]::new);
            final TagResolver[] resolvers = java.util.Arrays.copyOf(parsed, parsed.length + 1);
            resolvers[parsed.length] = Placeholder.component("region", region.displayName());

            final RegionText text = new RegionText(
                    ColorUtils.color(region.memberBorderHologramText(), resolvers),
                    ColorUtils.color(region.visitorBorderHologramText(),
                            Placeholder.component("region", region.displayName())));
            if (text.equals(this.regionTexts.put(entry.getKey(), text))) continue;

            for (final Viewer viewer : this.viewers.values()) {
                final RegionMarker marker = viewer.markers.get(entry.getKey());
                if (marker == null) continue;
                final Player player = Bukkit.getPlayer(viewer.playerId);
                if (player == null || !player.isOnline()) continue;
                try {
                    marker.text.updateText(player, text.forMember(marker.member));
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                }
            }
        }
    }

    private void updateMarkers(Player player, Viewer viewer, Location position, boolean member) {
        if (this.regionBorders.isEmpty()) return;
        final World world = player.getWorld();

        for (final var entry : this.regionBorders.entrySet()) {
            final String id = entry.getKey();
            final RegionMarker current = viewer.markers.get(id);
            final BoundaryPoint edge = entry.getValue().nearest(position,
                    current == null ? MARKER_ENTER_RADIUS : MARKER_EXIT_RADIUS);
            if (edge == null) {
                this.removeMarker(viewer, id);
                continue;
            }

            final double x = edge.x + MARKER_FRONT_OFFSET * edge.insideX;
            final double z = edge.z + MARKER_FRONT_OFFSET * edge.insideZ;
            if (!world.isChunkLoaded((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4)) {
                this.removeMarker(viewer, id);
                continue;
            }

            RegionMarker marker = current;
            if (marker != null && marker.member != member) {
                this.removeMarker(viewer, id);
                marker = null;
            }

            final Location base = new Location(world, x, position.getY() + MARKER_INTERACTION_Y, z);
            final Location textLocation = base.clone().add(0, MARKER_TEXT_Y, 0);
            if (marker == null) {
                try {
                    viewer.markers.put(id, this.spawnMarker(player, this.regionTexts.get(id),
                            textLocation, base, member));
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                }
                continue;
            }

            if (marker.text.getLocation().distanceSquared(textLocation) <= MARKER_MOVE_SQUARED)
                continue;

            try {
                marker.text.move(player, textLocation);
                if (marker.interaction != null) marker.interaction.teleport(base);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                this.removeMarker(viewer, id);
            }
        }
    }

    private RegionMarker spawnMarker(Player player, RegionText texts, Location textLocation,
                                     Location interactionLocation, boolean member) {
        final PacketTextDisplay text = new PacketTextDisplay(
                textLocation, texts.forMember(member),
                MARKER_TEXT_SCALE, MARKER_TEXT_BACKGROUND);
        Interaction interaction = null;
        try {
            text.show(player);
            if (member) {
                interaction = player.getWorld().spawn(interactionLocation, Interaction.class, entity -> {
                    entity.setPersistent(false);
                    entity.setVisibleByDefault(false);
                    entity.setInteractionWidth(2.4f);
                    entity.setInteractionHeight(2.0f);
                    entity.setResponsive(true);
                });
                player.showEntity(INSTANCE, interaction);
            }
            return new RegionMarker(text, interaction, member);
        } catch (RuntimeException exception) {
            if (interaction != null) interaction.remove();
            try {
                text.hide(player);
            } catch (RuntimeException cleanup) {
                exception.addSuppressed(cleanup);
            }
            throw exception;
        }
    }

    private void removeMarker(Viewer viewer, String id) {
        final RegionMarker marker = viewer.markers.remove(id);
        if (marker == null) return;
        final Player player = Bukkit.getPlayer(viewer.playerId);
        if (player != null && player.isOnline()) {
            try {
                marker.text.hide(player);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
            }
            if (marker.interaction != null) player.hideEntity(INSTANCE, marker.interaction);
        }
        if (marker.interaction != null) marker.interaction.remove();
    }

    private void clearMarkers(Viewer viewer) {
        for (final String id : List.copyOf(viewer.markers.keySet()))
            this.removeMarker(viewer, id);
    }

    @EventHandler
    public void onRightClick(PlayerInteractEntityEvent event) {
        final Player player = event.getPlayer();
        if (player.getWorld() != this.planet.getWorldInstance().getBukkitWorld()) return;
        final Viewer viewer = this.viewers.get(player.getUniqueId());
        if (viewer == null) return;

        for (final var entry : viewer.markers.entrySet()) {
            final Interaction interaction = entry.getValue().interaction;
            if (interaction == null || !interaction.equals(event.getRightClicked())) continue;
            event.setCancelled(true);

            final var data = this.planet.getPlanetData();
            if (!data.getMembersUUIDs(true).contains(player.getUniqueId())
                    || data.getUnlockedRegions().contains(entry.getKey())) {
                this.removeMarker(viewer, entry.getKey());
                return;
            }
            if (interaction.getLocation().distanceSquared(player.getLocation()) > 36) return;
            final var prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
            if (prPlayer != null)
                new PlanetRegionUnlockGUI(prPlayer, this.planet.getPlanetId(), entry.getKey()).show(player);
            return;
        }
    }

    private void logPacketFailure(RuntimeException exception) {
        if (this.packetFailureLogged) return;
        this.packetFailureLogged = true;
        DEBUG_LOGGER.error(DebugSourceImpl.PLANET_REGIONS,
                "Failed to render packet-only planet border for " + this.planet.getPlanetId(), exception);
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private record PanelKey(int runIndex, int band) {
    }

    private record RegionText(Component member, Component visitor) {
        Component forMember(boolean member) {
            return member ? this.member : this.visitor;
        }
    }

    private record BoundaryPoint(double x, double z, double insideX, double insideZ) {
        double distanceSquared(Location location) {
            final double dx = this.x - location.getX();
            final double dz = this.z - location.getZ();
            return dx * dx + dz * dz;
        }
    }

    private record RegionBorder(PlanetRegionConfig region, Map<Long, List<BoundaryPoint>> edges) {
        @Nullable BoundaryPoint nearest(Location location, double radius) {
            final int minX = (int) Math.floor(location.getX() - radius) >> 4;
            final int maxX = (int) Math.floor(location.getX() + radius) >> 4;
            final int minZ = (int) Math.floor(location.getZ() - radius) >> 4;
            final int maxZ = (int) Math.floor(location.getZ() + radius) >> 4;
            double best = radius * radius;
            BoundaryPoint nearest = null;
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (final BoundaryPoint edge : this.edges.getOrDefault(chunkKey(x, z), List.of())) {
                        final double distance = edge.distanceSquared(location);
                        if (distance > best) continue;
                        best = distance;
                        nearest = edge;
                    }
                }
            }
            return nearest;
        }
    }

    private record PanelGeometry(Vector3f translation, Quaternionf rotation,
                                 Vector3f scale, float width, float height) {
    }

    private static final class ActivePanel {
        private final PacketItemDisplay display;
        private final Set<UUID> viewers = new HashSet<>();
        private @Nullable PanelGeometry destination;
        private long emptySince = Long.MIN_VALUE;

        private ActivePanel(PacketItemDisplay display) {
            this(display, null);
        }

        private ActivePanel(PacketItemDisplay display, @Nullable PanelGeometry destination) {
            this.display = display;
            this.destination = destination;
        }
    }

    private static final class Viewer {
        private final UUID playerId;
        private final Set<PanelKey> visible = new HashSet<>();
        private final Set<Integer> selectedRuns = new HashSet<>();
        private final Map<String, RegionMarker> markers = new HashMap<>();
        private double lastX = Double.NaN;
        private double lastZ = Double.NaN;
        private int centerBand = Integer.MIN_VALUE;
        private int otherBand = Integer.MIN_VALUE;
        private long lastRefresh = Long.MIN_VALUE;
        private long seenAt = Long.MIN_VALUE;

        private Viewer(UUID playerId) {
            this.playerId = playerId;
        }
    }

    private record RegionMarker(PacketTextDisplay text, @Nullable Interaction interaction, boolean member) {
    }
}
