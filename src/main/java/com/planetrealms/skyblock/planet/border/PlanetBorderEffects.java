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
    private static final int EXPANSION_TICKS = 25;
    private static final double MAX_MATCH_DISTANCE = 48.0;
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
    // A little extra width hides seams between independently animated panels.
    private static final float PANEL_SEAM_OVERLAP = 0.35f;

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
    private @Nullable BorderTransition transition;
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

    public void refreshBorder() {
        if (!Bukkit.isPrimaryThread()) {
            this.scheduleSync("planet_border_refresh", this::refreshBorder);
            return;
        }
        // Region locks (or initial/idle refreshes) keep the existing instant
        // update. Only expanding the unlocked area uses the panel animation.
        if (this.transition != null)
            this.finishTransition();

        final Set<String> unlocked = this.planet.getPlanetData().getUnlockedRegions();
        if (this.task == null || !unlocked.containsAll(this.unlockedSnapshot)
                || unlocked.size() <= this.unlockedSnapshot.size()
                || this.panels.values().stream().noneMatch(panel -> !panel.viewers.isEmpty())) {
            this.stop();
            this.indexBorder();
            this.start();
            return;
        }
        this.animateExpansion();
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
        HandlerList.unregisterAll(this);
        if (this.transition != null)
            this.finishTransition();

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
        this.viewers.clear();
        this.panels.clear();
        this.regionBorders.clear();
        this.regionTexts.clear();
        this.unlockedSnapshot = Set.of();
    }

    /**
     * Match active old runs to new runs once on unlock. The panels remain
     * shared between viewers and each receives only one interpolation packet.
     * An unmatched old panel shrinks as it travels toward the new perimeter;
     * newly introduced segments become visible once the motion completes.
     */
    private void animateExpansion() {
        final List<PlanetBorderOutline.Segment> oldRuns = this.runs;
        final List<PlanetBorderOutline.Segment> newRuns =
                this.planet.getBorder().getOutline().getSegments();

        final Set<Integer> visibleRuns = new HashSet<>();
        for (final var entry : this.panels.entrySet()) {
            if (!entry.getValue().viewers.isEmpty())
                visibleRuns.add(entry.getKey().runIndex());
        }

        final List<RunMatch> candidates = new ArrayList<>();
        for (final int oldIndex : visibleRuns) {
            final var old = oldRuns.get(oldIndex);
            final double oldX = midpointX(old), oldZ = midpointZ(old);
            for (int newIndex = 0; newIndex < newRuns.size(); newIndex++) {
                final var next = newRuns.get(newIndex);
                final double distance = Math.hypot(midpointX(next) - oldX, midpointZ(next) - oldZ);
                if (distance > MAX_MATCH_DISTANCE) continue;

                final double alignment = Math.abs(
                        ((old.endX() - old.startX()) * (next.endX() - next.startX())
                                + (old.endZ() - old.startZ()) * (next.endZ() - next.startZ()))
                                / (old.length() * next.length()));
                if (alignment < 0.7) continue;
                // Match shared endpoints rather than just midpoints.
                // Midpoint-only matching can pair unrelated parallel strips,
                // leaving an entire section uncovered as they fly apart.
                final double direct = endpointDistanceSquared(
                        old.startX(), old.startZ(), next.startX(), next.startZ())
                        + endpointDistanceSquared(
                        old.endX(), old.endZ(), next.endX(), next.endZ());
                final double reversed = endpointDistanceSquared(
                        old.startX(), old.startZ(), next.endX(), next.endZ())
                        + endpointDistanceSquared(
                        old.endX(), old.endZ(), next.startX(), next.startZ());
                final double score = Math.min(direct, reversed)
                        + (1 - alignment) * 64;
                candidates.add(new RunMatch(oldIndex, newIndex, score));
            }
        }
        candidates.sort(Comparator.comparingDouble(RunMatch::score));
        final Map<Integer, Integer> matched = new HashMap<>();
        final Set<Integer> usedNew = new HashSet<>();
        for (final RunMatch candidate : candidates) {
            if (!matched.containsKey(candidate.oldIndex()) && usedNew.add(candidate.newIndex()))
                matched.put(candidate.oldIndex(), candidate.newIndex());
        }

        final World world = this.planet.getWorldInstance().getBukkitWorld();
        final Map<PanelKey, ActivePanel> reused = new HashMap<>();
        final List<ActivePanel> retiring = new ArrayList<>();
        final Set<PanelKey> reanchor = new HashSet<>();
        final Set<PanelKey> resized = new HashSet<>();
        for (final var entry : this.panels.entrySet()) {
            final ActivePanel panel = entry.getValue();
            if (panel.viewers.isEmpty()) continue;

            final PanelKey oldKey = entry.getKey();
            final var oldRun = oldRuns.get(oldKey.runIndex());
            final Integer newIndex = matched.get(oldKey.runIndex());
            if (newIndex == null) {
                retiring.add(panel);
                final var target = closestRun(oldRun, newRuns);
                final double distance = target == null ? 0 : Math.hypot(
                        midpointX(target) - midpointX(oldRun),
                        midpointZ(target) - midpointZ(oldRun));
                final double part = distance == 0 ? 0 : Math.min(1, 12.0 / distance);
                final double centerX = midpointX(oldRun)
                        + (target == null ? 0 : (midpointX(target) - midpointX(oldRun)) * part);
                final double centerZ = midpointZ(oldRun)
                        + (target == null ? 0 : (midpointZ(target) - midpointZ(oldRun)) * part);
                this.animatePanel(panel, new Location(world, centerX,
                                oldKey.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2, centerZ),
                        angle(oldRun), 0.02f, oldRun.length());
                continue;
            }

            final var next = newRuns.get(newIndex);
            final PanelKey nextKey = new PanelKey(newIndex, oldKey.band());
            reused.put(nextKey, panel);
            if (!sameGeometry(oldRun, next)) {
                this.animatePanel(panel, new Location(world, midpointX(next),
                                nextKey.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2, midpointZ(next)),
                        closestAngle(oldRun, next),
                        (float) next.length() + PANEL_SEAM_OVERLAP,
                        oldRun.length() + PANEL_SEAM_OVERLAP);
                resized.add(nextKey);

                final Location origin = panel.display.getOrigin();
                final double moved = Math.hypot(origin.getX() - midpointX(next),
                        origin.getZ() - midpointZ(next));
                // Display culling is centered on the entity's spawn position,
                // not its transform translation. Large same-chunk movements
                // need reanchoring too, or the panel can disappear entirely
                // despite being visible within the player's view.
                if (moved > Math.max(2.0, next.length() * 0.25)
                        || (origin.getBlockX() >> 4) != ((int) Math.floor(midpointX(next)) >> 4)
                        || (origin.getBlockZ() >> 4) != ((int) Math.floor(midpointZ(next)) >> 4))
                    reanchor.add(nextKey);
            }
        }

        for (final Viewer viewer : this.viewers.values()) {
            final Set<PanelKey> visible = new HashSet<>();
            for (final PanelKey oldKey : viewer.visible) {
                final Integer nextIndex = matched.get(oldKey.runIndex());
                if (nextIndex != null)
                    visible.add(new PanelKey(nextIndex, oldKey.band()));
            }
            viewer.visible.clear();
            viewer.visible.addAll(visible);
            viewer.selectedRuns.clear();
            for (final PanelKey key : visible)
                viewer.selectedRuns.add(key.runIndex());
        }

        this.panels.clear();
        this.panels.putAll(reused);
        this.indexBorder();
        this.indexRegions();
        resized.addAll(this.growNewPanels(new HashSet<>(matched.values()), oldRuns));
        for (final Viewer viewer : this.viewers.values()) {
            // Remove old unlock markers immediately. They are unrelated to
            // the rendered panel transition.
            for (final String id : List.copyOf(viewer.markers.keySet())) {
                if (!this.regionBorders.containsKey(id))
                    this.removeMarker(viewer, id);
            }
        }

        // Force each viewer to reconcile the *new* outline immediately. Some
        // viewers never received the old display matched to a particular run,
        // and must not wait until the whole animation finishes to see it.
        for (final Viewer viewer : this.viewers.values())
            viewer.lastRefresh = Long.MIN_VALUE;

        this.transition = new BorderTransition(this.tickCount + EXPANSION_TICKS,
                retiring, reanchor, resized);
    }

    /**
     * The truly new parts of an irregular outline have no old entity to
     * reuse. Spawn only currently visible new runs at almost-zero width,
     * then expand them client-side using the same interpolation interval.
     */
    private Set<PanelKey> growNewPanels(Set<Integer> matchedTargets,
                                      List<PlanetBorderOutline.Segment> oldRuns) {
        final Map<PanelKey, List<Player>> recipients = new HashMap<>();
        final Set<PanelKey> grown = new HashSet<>();
        for (final Viewer viewer : this.viewers.values()) {
            final Player player = Bukkit.getPlayer(viewer.playerId);
            if (player == null || !player.isOnline()
                    || player.getWorld() != this.planet.getWorldInstance().getBukkitWorld())
                continue;

            final Location at = player.getLocation();
            final int band = (int) Math.floor(at.getY() / PANEL_HEIGHT);
            final int other = at.getY() - band * PANEL_HEIGHT < PANEL_HEIGHT / 2
                    ? band - 1 : band + 1;
            final List<Integer> nearby = this.nearbyRuns(at);
            nearby.removeIf(index -> this.runs.get(index).distanceSquared(at)
                    > ENTER_RADIUS * ENTER_RADIUS);
            nearby.sort(Comparator.comparingDouble(index -> this.runs.get(index).distanceSquared(at)));

            // Use the same closest-run budget as normal rendering. Filtering
            // matched runs *before* taking that budget could leave new gaps or
            // cause a new panel to pop into existence on the next update.
            for (int i = 0; i < Math.min(MAX_RUNS_PER_PLAYER, nearby.size()); i++) {
                final int index = nearby.get(i);
                if (matchedTargets.contains(index)) continue;
                for (final int slice : new int[]{band, other}) {
                    final double bottom = slice * PANEL_HEIGHT;
                    if (bottom + PANEL_HEIGHT <= at.getWorld().getMinHeight()
                            || bottom >= at.getWorld().getMaxHeight())
                        continue;
                    final PanelKey key = new PanelKey(index, slice);
                    if (!viewer.visible.contains(key))
                        recipients.computeIfAbsent(key, _ -> new ArrayList<>()).add(player);
                }
            }
        }

        final World world = this.planet.getWorldInstance().getBukkitWorld();
        for (final var entry : recipients.entrySet()) {
            if (this.panels.size() >= MAX_ACTIVE_PANELS) break;
            final PanelKey key = entry.getKey();
            final ActivePanel panel;
            try {
                panel = this.createPanel(world, key,
                        closestOldEndpoint(this.runs.get(key.runIndex()), oldRuns));
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                continue;
            }
            if (panel == null) continue;

            final List<Player> shown = new ArrayList<>();
            for (final Player player : entry.getValue()) {
                try {
                    panel.display.show(player);
                    shown.add(player);
                    panel.viewers.add(player.getUniqueId());
                    final Viewer viewer = this.viewers.get(player.getUniqueId());
                    if (viewer != null) {
                        viewer.visible.add(key);
                        viewer.selectedRuns.add(key.runIndex());
                    }
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                    this.hidePanel(panel, player);
                }
            }
            if (shown.isEmpty()) continue;
            this.panels.put(key, panel);
            grown.add(key);
            final var run = this.runs.get(key.runIndex());
            try {
                panel.display.interpolateTo(shown,
                        new Location(world, midpointX(run),
                                key.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2, midpointZ(run)),
                        new Quaternionf().rotationY(angle(run)),
                        new Vector3f((float) run.length() + PANEL_SEAM_OVERLAP,
                                (float) PANEL_HEIGHT, PANEL_DEPTH),
                        (float) (run.length() * 2 + 1), (float) PANEL_HEIGHT + 1,
                        EXPANSION_TICKS);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
            }
        }
        return grown;
    }

    /**
     * Grow a new segment outward from whichever endpoint was nearest the
     * previous perimeter. Scaling and translating from that same endpoint
     * keeps one end attached throughout the interpolation, unlike growing
     * from the center and exposing two open ends.
     */
    private static PlanetBorderOutline.Point closestOldEndpoint(
            PlanetBorderOutline.Segment run,
            List<PlanetBorderOutline.Segment> oldRuns
    ) {
        double fromStart = Double.POSITIVE_INFINITY;
        double fromEnd = Double.POSITIVE_INFINITY;
        for (final var old : oldRuns) {
            fromStart = Math.min(fromStart,
                    old.distanceSquared(run.startX(), run.startZ()));
            fromEnd = Math.min(fromEnd,
                    old.distanceSquared(run.endX(), run.endZ()));
        }
        return fromStart <= fromEnd
                ? new PlanetBorderOutline.Point(run.startX(), run.startZ())
                : new PlanetBorderOutline.Point(run.endX(), run.endZ());
    }

    private void animatePanel(ActivePanel panel, Location center, float yaw, float length,
                              double oldLength) {
        final List<Player> recipients = new ArrayList<>();
        for (final UUID id : panel.viewers) {
            final Player player = Bukkit.getPlayer(id);
            if (player != null && player.isOnline()
                    && player.getWorld() == this.planet.getWorldInstance().getBukkitWorld())
                recipients.add(player);
        }
        if (recipients.isEmpty()) return;

        final Location origin = panel.display.getOrigin();
        final float extent = (float) (Math.max(oldLength, length)
                + 2 * origin.distance(center) + 2);
        try {
            panel.display.interpolateTo(
                    recipients, center, new Quaternionf().rotationY(yaw),
                    new Vector3f(length, (float) PANEL_HEIGHT, PANEL_DEPTH),
                    extent, (float) PANEL_HEIGHT + 1, EXPANSION_TICKS
            );
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
        }
    }

    private void finishTransition() {
        final BorderTransition completed = this.transition;
        if (completed == null) return;
        this.transition = null;

        // Retiring panels are no longer part of the new outline, but their
        // original viewers must receive a destroy after the interpolation.
        for (final ActivePanel panel : completed.retiring) {
            for (final UUID id : panel.viewers) {
                final Player player = Bukkit.getPlayer(id);
                if (player != null && player.isOnline()
                        && player.getWorld() == this.planet.getWorldInstance().getBukkitWorld())
                    this.hidePanel(panel, player);
            }
            panel.viewers.clear();
        }

        // Cross-chunk moves need a new spawn origin. Replace the display in
        // the same tick rather than leaving a visible hole until the next
        // periodic viewer update (which can take another five ticks).
        final World world = this.planet.getWorldInstance().getBukkitWorld();
        for (final PanelKey key : completed.reanchor) {
            final ActivePanel panel = this.panels.remove(key);
            if (panel == null) continue;

            final Set<UUID> recipients = Set.copyOf(panel.viewers);
            for (final UUID id : recipients) {
                final Player player = Bukkit.getPlayer(id);
                if (player != null && player.isOnline() && player.getWorld() == world)
                    this.hidePanel(panel, player);
                final Viewer viewer = this.viewers.get(id);
                if (viewer != null) viewer.visible.remove(key);
            }
            panel.viewers.clear();

            final ActivePanel anchored = this.obtainPanel(world, key);
            if (anchored == null) continue;
            for (final UUID id : recipients) {
                final Viewer viewer = this.viewers.get(id);
                final Player player = Bukkit.getPlayer(id);
                if (viewer == null || player == null || !player.isOnline()
                        || player.getWorld() != world) continue;
                try {
                    anchored.display.show(player);
                    anchored.viewers.add(id);
                    viewer.visible.add(key);
                    anchored.emptySince = Long.MIN_VALUE;
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                    this.hidePanel(anchored, player);
                }
            }
        }

        // Wide culling bounds are needed during travel, but must not remain
        // permanently on displays whose entity IDs we retained.
        for (final PanelKey key : completed.resized) {
            final ActivePanel panel = this.panels.get(key);
            if (panel == null) continue;
            final List<Player> recipients = new ArrayList<>();
            for (final UUID id : panel.viewers) {
                final Player player = Bukkit.getPlayer(id);
                if (player != null && player.isOnline()
                        && player.getWorld() == this.planet.getWorldInstance().getBukkitWorld())
                    recipients.add(player);
            }
            try {
                panel.display.updateBounds(recipients,
                        (float) this.runs.get(key.runIndex()).length() + PANEL_SEAM_OVERLAP + 1,
                        (float) PANEL_HEIGHT + 1);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
            }
        }

        for (final Viewer viewer : this.viewers.values()) {
            viewer.lastRefresh = Long.MIN_VALUE;
            viewer.selectedRuns.clear();
        }
    }

    private static double endpointDistanceSquared(double ax, double az, double bx, double bz) {
        final double dx = ax - bx, dz = az - bz;
        return dx * dx + dz * dz;
    }

    private static boolean sameGeometry(PlanetBorderOutline.Segment first,
                                        PlanetBorderOutline.Segment second) {
        return (first.startX() == second.startX() && first.startZ() == second.startZ()
                && first.endX() == second.endX() && first.endZ() == second.endZ())
                || (first.startX() == second.endX() && first.startZ() == second.endZ()
                && first.endX() == second.startX() && first.endZ() == second.startZ());
    }

    private static double midpointX(PlanetBorderOutline.Segment run) {
        return (run.startX() + run.endX()) / 2;
    }

    private static double midpointZ(PlanetBorderOutline.Segment run) {
        return (run.startZ() + run.endZ()) / 2;
    }

    private static float angle(PlanetBorderOutline.Segment run) {
        return (float) -Math.atan2(run.endZ() - run.startZ(), run.endX() - run.startX());
    }

    private static float closestAngle(PlanetBorderOutline.Segment old,
                                      PlanetBorderOutline.Segment next) {
        final float previous = angle(old);
        float target = angle(next);
        while (target - previous > Math.PI / 2) target -= (float) Math.PI;
        while (previous - target > Math.PI / 2) target += (float) Math.PI;
        return target;
    }

    private static @Nullable PlanetBorderOutline.Segment closestRun(
            PlanetBorderOutline.Segment from, List<PlanetBorderOutline.Segment> targets) {
        PlanetBorderOutline.Segment nearest = null;
        double distance = Double.POSITIVE_INFINITY;
        for (final var target : targets) {
            final double dx = midpointX(target) - midpointX(from);
            final double dz = midpointZ(target) - midpointZ(from);
            final double squared = dx * dx + dz * dz;
            if (squared < distance) {
                nearest = target;
                distance = squared;
            }
        }
        return nearest;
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
        if (!this.unlockedSnapshot.equals(this.planet.getPlanetData().getUnlockedRegions())) {
            // A remote unlock/lock may change the saved regions without directly
            // refreshing this instance's border.
            this.planet.setBorder();
            return;
        }

        this.tickCount += UPDATE_TICKS;
        if (this.transition != null && this.tickCount >= this.transition.endTick)
            this.finishTransition();

        if (this.tickCount % TEXT_UPDATE_TICKS == 0)
            this.refreshTexts();
        this.panels.entrySet().removeIf(entry -> entry.getValue().viewers.isEmpty()
                && this.tickCount - entry.getValue().emptySince >= IDLE_RETENTION_TICKS);

        final var members = this.planet.getPlanetData().getMembersUUIDs(true);
        for (final Player player : this.planet.getWorldInstance().getBukkitWorld().getPlayers()) {
            final Viewer viewer = this.viewers.computeIfAbsent(player.getUniqueId(), Viewer::new);
            viewer.seenAt = this.tickCount;
            // Keep normal visibility reconciliation running during animations.
            // Otherwise segments that are matched globally but missing for a
            // particular viewer remain invisible until the animation ends.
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
        return this.createPanel(world, key, null);
    }

    private @Nullable ActivePanel createPanel(
            World world, PanelKey key, @Nullable PlanetBorderOutline.Point growingFrom) {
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
        final PacketItemDisplay display = new PacketItemDisplay(
                new Location(world, x, key.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2, z),
                this.panelItem,
                new Vector3f((float) ((growingFrom == null ? centerX : growingFrom.x()) - x),
                        0, (float) ((growingFrom == null ? centerZ : growingFrom.z()) - z)),
                new Quaternionf().rotationY(yaw),
                new Vector3f(growingFrom != null ? 0.02f
                                : (float) run.length() + PANEL_SEAM_OVERLAP,
                        (float) PANEL_HEIGHT, PANEL_DEPTH),
                (float) (run.length() * (centered ? 1 : 2) + 1),
                (float) PANEL_HEIGHT + 1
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

    private record RunMatch(int oldIndex, int newIndex, double score) {
    }

    private record BorderTransition(long endTick,
                                    List<ActivePanel> retiring, Set<PanelKey> reanchor,
                                    Set<PanelKey> resized) {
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

    private static final class ActivePanel {
        private final PacketItemDisplay display;
        private final Set<UUID> viewers = new HashSet<>();
        private long emptySince = Long.MIN_VALUE;

        private ActivePanel(PacketItemDisplay display) {
            this.display = display;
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
