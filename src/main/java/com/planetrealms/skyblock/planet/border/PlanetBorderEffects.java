package com.planetrealms.skyblock.planet.border;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import net.kyori.adventure.text.Component;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.upgrade.gui.PlanetRegionUnlockGUI;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.PlanetInstanceRequirementContext;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Interaction;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import io.papermc.paper.event.packet.PlayerChunkLoadEvent;
import io.papermc.paper.event.packet.PlayerChunkUnloadEvent;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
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

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Renders the planet border as nearby, double-sided Deep Tint panels.
 *
 * <p>The panels use a custom item model from the resource pack, not ItemsAdder
 * or ModelEngine at runtime. Nearby segments share their panels between
 * viewers. Short staircase turns may be represented by a single diagonal
 * visual panel, within a bounded deviation of the true border. Heights stay
 * fixed in world coordinates as the player ascends or descends.</p>
 *
 * <p>Packet sending and region marker lifecycle run on the main thread.</p>
 */
public final class PlanetBorderEffects implements Listener {

    // Spawn slightly before the barrier becomes close; keep already-visible
    // sections longer so walking around the threshold does not cause flicker.
    private static final int UPDATE_INTERVAL_TICKS = 5;
    private static final int MARKER_TEXT_REFRESH_TICKS = 20;
    private static final int ENTER_RADIUS = 23;
    private static final int EXIT_RADIUS = 28;
    private static final double MOVEMENT_REFRESH_DISTANCE_SQUARED = 0.5 * 0.5;
    private static final int STATIONARY_REFRESH_TICKS = 40;
    private static final int IDLE_PANEL_RETENTION_TICKS = 40;

    // Curved outlines used to exhaust the 14-run cap and leave missing pieces.
    // Simplified outlines typically need substantially fewer segments.
    private static final int MAX_RUNS_PER_PLAYER = 32;
    private static final int MAX_ACTIVE_PANELS = 192;
    private static final double RETAINED_RUN_PRIORITY = 20.0;

    // Render two consecutive world-anchored slices around the viewer.
    // Each slice is one flat panel, not multiple display lines.
    private static final double PANEL_HEIGHT = 6.0;
    private static final float PANEL_DEPTH_SCALE = 1.0f;

    // Marker visibility follows the player horizontally and vertically.
    // Keep the clickable Interaction and its TextDisplay in sync for each
    // viewer: a single shared world entity cannot follow two different Y levels.
    private static final double MARKER_ENTER_RADIUS = 24.0;
    private static final double MARKER_EXIT_RADIUS = 28.0;
    private static final double MARKER_INTERACTION_Y_OFFSET = 0.6;
    private static final double MARKER_TEXT_Y_OFFSET = 1.1;
    private static final double MARKER_FRONT_OFFSET = 0.75;
    private static final double MARKER_MOVE_EPSILON_SQUARED = 0.15 * 0.15;

    private final @NotNull PlanetInstance planet;
    private final @NotNull ItemStack panelItem;
    private @NotNull List<PlanetBorderOutline.Segment> runs;
    private final @NotNull Map<Long, List<Integer>> runsByChunk = new HashMap<>();
    private final @NotNull Map<PanelKey, ActivePanel> panels = new HashMap<>();
    private final @NotNull Map<String, RegionBorder> regionBorders = new HashMap<>();
    private final @NotNull Map<String, RegionText> regionTexts = new HashMap<>();
    private final @NotNull Map<UUID, Viewer> viewers = new HashMap<>();

    private @NotNull PlanetBorder border;
    private @NotNull Set<String> markerRegionSnapshot = Set.of();
    private @Nullable TaskContext task;
    private long refreshCount;
    private boolean packetFailureLogged;

    public PlanetBorderEffects(@NotNull PlanetInstance planet) {
        this.planet = planet;
        this.border = planet.getBorder();
        this.panelItem = this.createPanelItem();
        this.indexBorder();
    }

    public void start() {
        // Planet instances can be loaded from asynchronous callbacks. All
        // scheduler and entity operations are performed on the main thread.
        if (!Bukkit.isPrimaryThread()) {
            planet.getPlanetScheduler().schedule(
                    "planet_border_sync",
                    Tasks.sync(INSTANCE, _ -> this.start())
            );
            return;
        }

        if (this.task != null) return;

        Bukkit.getPluginManager().registerEvents(this, INSTANCE);
        this.createRegionMarkers();
        this.task = planet.getPlanetScheduler().schedule(
                "planet_border_update",
                Tasks.timer(
                        INSTANCE,
                        0L,
                        UPDATE_INTERVAL_TICKS,
                        _ -> this.tick()
                )
        );
    }

    public void refreshBorder() {
        // Remote upgrade and planet lifecycle callbacks may be asynchronous.
        // stop() removes entities and therefore must execute synchronously.
        if (!Bukkit.isPrimaryThread()) {
            planet.getPlanetScheduler().schedule(
                    "planet_border_refresh",
                    Tasks.sync(INSTANCE, _ -> this.refreshBorder())
            );
            return;
        }

        this.stop();
        this.border = this.planet.getBorder();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (!Bukkit.isPrimaryThread()) {
            planet.getPlanetScheduler().schedule(
                    "planet_border_stop",
                    Tasks.sync(INSTANCE, _ -> this.stop())
            );
            return;
        }

        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }

        HandlerList.unregisterAll(this);
        for (final var entry : this.viewers.entrySet()) {
            final Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null || !player.isOnline()) continue;
            for (final PanelKey key : entry.getValue().visible) {
                final ActivePanel panel = this.panels.get(key);
                if (panel != null) this.hidePanelSafely(panel, player);
            }
        }
        for (final Viewer viewer : this.viewers.values())
            this.removeAllRegionMarkers(viewer);
        this.regionBorders.clear();
        this.regionTexts.clear();
        this.markerRegionSnapshot = Set.of();
        this.panels.clear();
        this.viewers.clear();
    }

    private @NotNull ItemStack createPanelItem() {
        final ItemStack item = new ItemStack(Material.PAPER);
        final ItemMeta meta = item.getItemMeta();
        meta.setItemModel(this.planet.getPlanetData().getPlanetConfig().borderItemModel());
        item.setItemMeta(meta);
        return item;
    }

    private void tick() {
        // Recover from any ownership mutation that did not go through the local
        // PlanetInstance, e.g. a remote data update, and remove stale labels.
        if (!this.markerRegionSnapshot.equals(this.planet.getPlanetData().getUnlockedRegions())) {
            this.planet.setBorder();
            return;
        }
        this.refreshCount += UPDATE_INTERVAL_TICKS;
        if (this.refreshCount % MARKER_TEXT_REFRESH_TICKS == 0)
            this.refreshRegionMarkerTexts();
        this.removeExpiredPanels();

        final World world = this.planet.getWorldInstance().getBukkitWorld();
        final Set<UUID> present = new HashSet<>();

        for (final Player player : world.getPlayers()) {
            present.add(player.getUniqueId());
            this.updatePlayer(player);
        }

        final Iterator<Map.Entry<UUID, Viewer>> iterator = this.viewers.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<UUID, Viewer> entry = iterator.next();
            if (present.contains(entry.getKey())) continue;

            final Player player = Bukkit.getPlayer(entry.getKey());
            for (final PanelKey key : entry.getValue().visible)
                this.release(player, entry.getKey(), key);
            this.removeAllRegionMarkers(entry.getValue());

            iterator.remove();
        }
    }

    private void updatePlayer(@NotNull Player player) {
        final UUID id = player.getUniqueId();
        final Viewer viewer = this.viewers.computeIfAbsent(id, Viewer::new);
        final Location location = player.getLocation();
        this.updateRegionMarkers(player, viewer, location);

        // All panel heights are fixed world coordinates, not relative to the player.
        // Retain the current six-block slice plus the adjacent slice facing Y.
        final int centerBand = (int) Math.floor(location.getY() / PANEL_HEIGHT);
        final double positionInBand = location.getY() - centerBand * PANEL_HEIGHT;
        int neighborBand = positionInBand < PANEL_HEIGHT / 2.0
                ? centerBand - 1
                : centerBand + 1;

        // Avoid switching the second vertical panel repeatedly when hovering
        // around the midpoint of a slice (jumping, flying or elevators).
        if (viewer.centerBand == centerBand) {
            if (viewer.neighborBand == centerBand - 1
                    && positionInBand < PANEL_HEIGHT / 2.0 + 0.5)
                neighborBand = centerBand - 1;
            else if (viewer.neighborBand == centerBand + 1
                    && positionInBand > PANEL_HEIGHT / 2.0 - 0.5)
                neighborBand = centerBand + 1;
        }

        final double dx = location.getX() - viewer.lastX;
        final double dz = location.getZ() - viewer.lastZ;
        if (viewer.lastRefresh != Long.MIN_VALUE
                && dx * dx + dz * dz < MOVEMENT_REFRESH_DISTANCE_SQUARED
                && viewer.centerBand == centerBand
                && viewer.neighborBand == neighborBand
                && this.refreshCount - viewer.lastRefresh < STATIONARY_REFRESH_TICKS)
            return;

        viewer.lastX = location.getX();
        viewer.lastZ = location.getZ();
        viewer.centerBand = centerBand;
        viewer.neighborBand = neighborBand;
        viewer.lastRefresh = this.refreshCount;

        // A run is admitted at ENTER_RADIUS. Once shown, it remains eligible
        // until EXIT_RADIUS, preventing visibly popping on/off at one threshold.
        final List<Integer> nearby = this.nearbyRuns(location);
        final double enterSquared = (double) ENTER_RADIUS * ENTER_RADIUS;
        final double exitSquared = (double) EXIT_RADIUS * EXIT_RADIUS;
        nearby.removeIf(index -> {
            final double distanceSquared = this.runs.get(index).distanceSquared(location);
            return distanceSquared > (viewer.selectedRuns.contains(index)
                    ? exitSquared
                    : enterSquared);
        });
        nearby.sort(Comparator.comparingDouble(index ->
                this.runs.get(index).distanceSquared(location)
                        - (viewer.selectedRuns.contains(index) ? RETAINED_RUN_PRIORITY : 0.0)
        ));

        final Set<PanelKey> wanted = new HashSet<>();
        final World world = player.getWorld();
        final int limit = Math.min(nearby.size(), MAX_RUNS_PER_PLAYER);

        for (int i = 0; i < limit; i++) {
            final int runIndex = nearby.get(i);
            for (int slice = 0; slice < 2; slice++) {
                final int band = slice == 0 ? centerBand : neighborBand;
                final double bottomY = band * PANEL_HEIGHT;
                if (bottomY + PANEL_HEIGHT <= world.getMinHeight()
                        || bottomY >= world.getMaxHeight())
                    continue;

                wanted.add(new PanelKey(runIndex, band));
            }
        }

        // Release first, so idle panels can be reused by this player or others.
        final Iterator<PanelKey> iterator = viewer.visible.iterator();
        while (iterator.hasNext()) {
            final PanelKey key = iterator.next();
            if (wanted.contains(key)) continue;

            this.release(player, id, key);
            iterator.remove();
        }

        for (final PanelKey key : wanted) {
            if (viewer.visible.contains(key)) continue;

            ActivePanel panel = this.panels.get(key);
            if (panel == null) {
                // Prefer reclaiming idle packet descriptions to starving new
                // visible regions when players move to another area.
                if (this.panels.size() >= MAX_ACTIVE_PANELS)
                    this.reclaimIdlePanels();
                if (this.panels.size() >= MAX_ACTIVE_PANELS) continue;

                try {
                    panel = this.createPanel(world, key);
                    if (panel == null) continue;
                    this.panels.put(key, panel);
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                    continue;
                }
            }

            try {
                panel.display.show(player);
                panel.emptySinceTick = Long.MIN_VALUE;
                panel.viewers.add(id);
                viewer.visible.add(key);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                // Do not cache a failed spawn as visible. Retry on the next
                // refresh, including if the client's chunk was not yet loaded.
                this.panels.remove(key);
            }
        }

        // Only actually visible runs qualify for the wider exit radius. Runs
        // whose chunks are unloaded or which hit a cap should not linger.
        viewer.selectedRuns.clear();
        for (final PanelKey key : viewer.visible)
            viewer.selectedRuns.add(key.runIndex());
    }

    private void release(@Nullable Player player, @NotNull UUID id, @NotNull PanelKey key) {
        final ActivePanel panel = this.panels.get(key);
        if (panel == null) return;

        if (player != null && player.isOnline()
                && player.getWorld().equals(this.planet.getWorldInstance().getBukkitWorld()))
            this.hidePanelSafely(panel, player);

        panel.viewers.remove(id);
        if (!panel.viewers.isEmpty()) return;

        // Packet-only display descriptions are cheap to retain briefly. This prevents
        // expensive entity spawn/despawn churn during rapid movement.
        panel.emptySinceTick = this.refreshCount;
    }

    private void removeExpiredPanels() {
        this.panels.entrySet().removeIf(entry ->
                entry.getValue().viewers.isEmpty()
                        && this.refreshCount - entry.getValue().emptySinceTick >= IDLE_PANEL_RETENTION_TICKS);
    }

    private void reclaimIdlePanels() {
        if (this.panels.size() < MAX_ACTIVE_PANELS) return;
        final Iterator<Map.Entry<PanelKey, ActivePanel>> iterator = this.panels.entrySet().iterator();
        while (iterator.hasNext() && this.panels.size() >= MAX_ACTIVE_PANELS) {
            if (!iterator.next().getValue().viewers.isEmpty()) continue;
            iterator.remove();
        }
    }

    private @Nullable ActivePanel createPanel(@NotNull World world, @NotNull PanelKey key) {
        final PlanetBorderOutline.Segment run = this.runs.get(key.runIndex());
        final double centerX = (run.startX() + run.endX()) / 2.0;
        final double centerZ = (run.startZ() + run.endZ()) / 2.0;

        // Prefer a centered entity origin, but allow an already-loaded end
        // chunk as fallback. Without this, a long section can pop in very late
        // when only its near endpoint's chunk has loaded.
        double originX = centerX;
        double originZ = centerZ;
        boolean centered = true;
        if (!world.isChunkLoaded(((int) Math.floor(centerX)) >> 4,
                ((int) Math.floor(centerZ)) >> 4)) {
            if (world.isChunkLoaded(((int) Math.floor(run.startX())) >> 4,
                    ((int) Math.floor(run.startZ())) >> 4)) {
                originX = run.startX();
                originZ = run.startZ();
            } else if (world.isChunkLoaded(((int) Math.floor(run.endX())) >> 4,
                    ((int) Math.floor(run.endZ())) >> 4)) {
                originX = run.endX();
                originZ = run.endZ();
            } else {
                return null;
            }
            centered = false;
        }

        final double centerY = key.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2.0;
        final Location spawn = new Location(world, originX, centerY, originZ);
        final Vector3f translation = new Vector3f(
                (float) (centerX - originX), 0, (float) (centerZ - originZ)
        );
        final float cullingWidth = (float) (run.length() * (centered ? 1.0 : 2.0) + 1.0);

        // The model lies in local XY. A negative Y rotation turns its +X axis
        // into the appropriate world X/Z direction for diagonals and straight
        // segments alike. Its origin is at the center of the run.
        final float yaw = (float) -Math.atan2(
                run.endZ() - run.startZ(),
                run.endX() - run.startX()
        );
        final Quaternionf rotation = new Quaternionf().rotationY(yaw);
        final Vector3f scale = new Vector3f(
                (float) run.length(), (float) PANEL_HEIGHT, PANEL_DEPTH_SCALE
        );

        final PacketItemDisplay display = new PacketItemDisplay(
                spawn, this.panelItem, translation, rotation, scale,
                cullingWidth, (float) PANEL_HEIGHT + 1.0f
        );

        return new ActivePanel(display);
    }

    /**
     * Index the shared simplified outline; rendering and collision now use
     * exactly the same segments, even at staircase corners.
     */
    private void indexBorder() {
        this.runs = this.border.getOutline().getSegments();
        this.runsByChunk.clear();

        for (int i = 0; i < this.runs.size(); i++) {
            final PlanetBorderOutline.Segment run = this.runs.get(i);
            final int minChunkX = ((int) Math.floor(Math.min(run.startX(), run.endX()))) >> 4;
            final int maxChunkX = ((int) Math.floor(Math.max(run.startX(), run.endX()))) >> 4;
            final int minChunkZ = ((int) Math.floor(Math.min(run.startZ(), run.endZ()))) >> 4;
            final int maxChunkZ = ((int) Math.floor(Math.max(run.startZ(), run.endZ()))) >> 4;

            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                    this.runsByChunk.computeIfAbsent(
                            chunkKey(chunkX, chunkZ), ignored -> new ArrayList<>()
                    ).add(i);
                }
            }
        }
    }

    private @NotNull List<Integer> nearbyRuns(@NotNull Location location) {
        final int x = location.getBlockX();
        final int z = location.getBlockZ();
        final int minChunkX = (x - PlanetBorderEffects.EXIT_RADIUS) >> 4;
        final int maxChunkX = (x + PlanetBorderEffects.EXIT_RADIUS) >> 4;
        final int minChunkZ = (z - PlanetBorderEffects.EXIT_RADIUS) >> 4;
        final int maxChunkZ = (z + PlanetBorderEffects.EXIT_RADIUS) >> 4;
        final Set<Integer> indices = new HashSet<>();

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                indices.addAll(this.runsByChunk.getOrDefault(
                        chunkKey(chunkX, chunkZ), List.of()
                ));
            }
        }

        final double radiusSquared = (double) PlanetBorderEffects.EXIT_RADIUS * PlanetBorderEffects.EXIT_RADIUS;
        indices.removeIf(index -> this.runs.get(index).distanceSquared(location) > radiusSquared);
        return new ArrayList<>(indices);
    }

    /**
     * A packet-only entity isn't tracked by Minecraft's chunk/entity tracker.
     * If its spawn packet arrives before a player's chunk, the client can drop
     * it. After Paper sends that chunk, let the normal rendering tick respawn
     * the panel with the same culling rules.
     */
    @EventHandler
    public void onPlayerChunkLoad(@NotNull PlayerChunkLoadEvent event) {
        this.onClientChunkChange(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
    }

    @EventHandler
    public void onPlayerChunkUnload(@NotNull PlayerChunkUnloadEvent event) {
        this.onClientChunkChange(event.getPlayer(), event.getChunk().getX(), event.getChunk().getZ());
    }

    private void onClientChunkChange(@NotNull Player player, int x, int z) {
        if (!Bukkit.isPrimaryThread()) {
            planet.getPlanetScheduler().schedule(
                    "planet_border_client_chunk",
                    Tasks.sync(INSTANCE, _ -> this.invalidateClientChunk(player, x, z))
            );
            return;
        }
        this.invalidateClientChunk(player, x, z);
    }

    private void invalidateClientChunk(@NotNull Player player, int x, int z) {
        if (!player.getWorld().equals(this.planet.getWorldInstance().getBukkitWorld()))
            return;
        final Viewer viewer = this.viewers.get(player.getUniqueId());
        if (viewer == null) return;

        boolean removed = false;
        final Iterator<PanelKey> iterator = viewer.visible.iterator();
        while (iterator.hasNext()) {
            final PanelKey key = iterator.next();
            final ActivePanel panel = this.panels.get(key);
            if (panel == null || !panel.display.isInChunk(x, z)) continue;

            iterator.remove();
            panel.viewers.remove(player.getUniqueId());
            if (panel.viewers.isEmpty())
                panel.emptySinceTick = this.refreshCount;
            removed = true;
        }
        // Packet-only text has no vanilla entity tracker to respawn it after
        // a client chunk reload. Recreate the affected viewer's marker.
        for (final String id : List.copyOf(viewer.markers.keySet())) {
            final RegionMarker marker = viewer.markers.get(id);
            if (marker != null && marker.text().isInChunk(x, z))
                this.removeRegionMarker(viewer, id);
        }
        if (removed)
            viewer.lastRefresh = Long.MIN_VALUE;
    }

    private void hidePanelSafely(@NotNull ActivePanel panel, @NotNull Player player) {
        try {
            panel.display.hide(player);
        } catch (RuntimeException exception) {
            this.logPacketFailure(exception);
        }
    }

    private void logPacketFailure(@NotNull RuntimeException exception) {
        if (this.packetFailureLogged) return;
        this.packetFailureLogged = true;
        DEBUG_LOGGER.error(
                DebugSourceImpl.PLANET_REGIONS,
                "Failed to render packet-only planet border for " + this.planet.getPlanetId(),
                exception
        );
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private record PanelKey(int runIndex, int band) {
    }

    private static final class ActivePanel {
        private final @NotNull PacketItemDisplay display;
        private final @NotNull Set<UUID> viewers = new HashSet<>();
        private long emptySinceTick = Long.MIN_VALUE;

        private ActivePanel(@NotNull PacketItemDisplay display) {
            this.display = display;
        }
    }

    private static final class Viewer {
        private final UUID playerId;

        private Viewer(UUID playerId) {
            this.playerId = playerId;
        }

        private final @NotNull Set<PanelKey> visible = new HashSet<>();
        private final @NotNull Set<Integer> selectedRuns = new HashSet<>();
        private final @NotNull Map<String, RegionMarker> markers = new HashMap<>();
        private double lastX = Double.NaN;
        private double lastZ = Double.NaN;
        private int centerBand = Integer.MIN_VALUE;
        private int neighborBand = Integer.MIN_VALUE;
        private long lastRefresh = Long.MIN_VALUE;
    }

    /**
     * Cache points on the actual *shared* X/Z boundary between an unlocked
     * predecessor and a locked region. This runs only after a border refresh;
     * it doesn't spawn server entities until a viewer approaches that edge.
     */
    private void createRegionMarkers() {
        this.regionBorders.clear();
        final var data = this.planet.getPlanetData();
        this.markerRegionSnapshot = Set.copyOf(data.getUnlockedRegions());
        final var config = data.getPlanetConfig().regionsConfig();
        final Set<String> unlocked = data.getUnlockedRegions();

        for (final var loopRegion : config.getRegions().values()) {
            final String loopRegionId = loopRegion.id();
            if (!config.canUnlock(unlocked, loopRegionId)) continue;

            final Set<Long> targetCells = loopRegion.border().getCells();
            final List<BoundaryPoint> edges = new ArrayList<>();
            for (final String owned : unlocked) {
                final PlanetRegionConfig unlockedRegion = config.getRegions().get(owned);
                if (unlockedRegion == null || !unlockedRegion.unlocksRegions().contains(loopRegionId)) continue;

                for (final long cell : unlockedRegion.border().getCells()) {
                    final int x = PlanetBorder.x(cell);
                    final int z = PlanetBorder.z(cell);
                    // Point inward, toward the owned region, so the text
                    // sits in front of the visual wall and faces its visitors.
                    if (targetCells.contains(PlanetBorder.key(x + 1, z)))
                        edges.add(new BoundaryPoint(x + 1, z + 0.5, -1, 0));
                    if (targetCells.contains(PlanetBorder.key(x - 1, z)))
                        edges.add(new BoundaryPoint(x, z + 0.5, 1, 0));
                    if (targetCells.contains(PlanetBorder.key(x, z + 1)))
                        edges.add(new BoundaryPoint(x + 0.5, z + 1, 0, -1));
                    if (targetCells.contains(PlanetBorder.key(x, z - 1)))
                        edges.add(new BoundaryPoint(x + 0.5, z, 0, 1));
                }
            }

            if (edges.isEmpty()) continue;
            this.regionBorders.put(loopRegionId, new RegionBorder(loopRegion, List.copyOf(edges)));
        }
        this.refreshRegionMarkerTexts();
    }

    /**
     * Resolve planet-wide requirement progress once per region per second.
     * Each viewer receives their role's version, and only changed text results
     * in a packet. No TextDisplay is ever registered with the world.
     */
    private void refreshRegionMarkerTexts() {
        final var context = new PlanetInstanceRequirementContext(this.planet);
        for (final var entry : this.regionBorders.entrySet()) {
            final String id = entry.getKey();
            final PlanetRegionConfig region = entry.getValue().region();
            final List<Requirement> requirements = region.requirements().stream()
                    .map(requirement -> (Requirement) requirement.requirement())
                    .toList();
            final TagResolver[] requirementResolvers = RequirementUtils
                    .parseRequirementPlaceholders(requirements, context)
                    .toArray(TagResolver[]::new);
            final TagResolver[] resolvers = java.util.Arrays.copyOf(
                    requirementResolvers, requirementResolvers.length + 1);
            resolvers[requirementResolvers.length] =
                    net.kyori.adventure.text.minimessage.tag.resolver.Placeholder.component(
                            "region", region.displayName());
            final Component member = ColorUtils.color(region.memberBorderHologramText(), resolvers);
            final Component visitor = ColorUtils.color(region.visitorBorderHologramText(),
                    net.kyori.adventure.text.minimessage.tag.resolver.Placeholder.component(
                            "region", region.displayName()));
            final RegionText newText = new RegionText(member, visitor);
            if (newText.equals(this.regionTexts.put(id, newText))) continue;

            for (final Viewer viewer : this.viewers.values()) {
                final RegionMarker marker = viewer.markers.get(id);
                if (marker == null) continue;
                final Player player = Bukkit.getPlayer(viewer.playerId);
                if (player == null || !player.isOnline()) continue;
                try {
                    marker.text().updateText(player, newText.forMember(marker.member()));
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                }
            }
        }
    }

    /** Private text per viewer. Only members receive a clickable Interaction. */
    private void updateRegionMarkers(@NotNull Player player, @NotNull Viewer viewer,
                                     @NotNull Location playerLocation) {
        final World world = player.getWorld();
        final boolean member = this.planet.getPlanetData()
                .getMembersUUIDs(true).contains(player.getUniqueId());

        for (final var entry : this.regionBorders.entrySet()) {
            final String id = entry.getKey();
            final RegionBorder border = entry.getValue();
            RegionMarker current = viewer.markers.get(id);
            final BoundaryPoint nearest = border.closestPoint(playerLocation);
            final double radius = current == null ? MARKER_ENTER_RADIUS : MARKER_EXIT_RADIUS;

            if (nearest.distanceSquaredXZ(playerLocation) > radius * radius
                    || !world.isChunkLoaded(((int) Math.floor(nearest.x())) >> 4,
                    ((int) Math.floor(nearest.z())) >> 4)) {
                this.removeRegionMarker(viewer, id);
                continue;
            }

            // Membership changes may happen while a visitor is watching the
            // border. Rebuild the viewer marker so they gain/lose their hitbox.
            if (current != null && (current.member() != member
                    || current.insideX() != nearest.insideX()
                    || current.insideZ() != nearest.insideZ())) {
                // Reorient only when crossing to a differently facing wall,
                // never merely because the player moves or looks around.
                this.removeRegionMarker(viewer, id);
                current = null;
            }

            final Location base = new Location(world,
                    nearest.x() + MARKER_FRONT_OFFSET * nearest.insideX(),
                    playerLocation.getY() + MARKER_INTERACTION_Y_OFFSET,
                    nearest.z() + MARKER_FRONT_OFFSET * nearest.insideZ());
            final Location textLocation = base.clone().add(0, MARKER_TEXT_Y_OFFSET, 0);
            if (current == null) {
                try {
                    final RegionMarker marker = this.spawnRegionMarker(
                            player, border, textLocation, base, nearest, member);
                    viewer.markers.put(id, marker);
                } catch (RuntimeException exception) {
                    this.logPacketFailure(exception);
                }
                continue;
            }

            if (current.text().getLocation().distanceSquared(textLocation)
                    <= MARKER_MOVE_EPSILON_SQUARED) continue;

            try {
                current.text().move(player, textLocation);
                if (current.interaction() != null)
                    current.interaction().teleport(base);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
                this.removeRegionMarker(viewer, id);
            }
        }
    }

    private @NotNull RegionMarker spawnRegionMarker(@NotNull Player player,
                                                    @NotNull RegionBorder border,
                                                    @NotNull Location textLocation,
                                                    @NotNull Location interactionLocation,
                                                    @NotNull BoundaryPoint edge,
                                                    boolean member) {
        final RegionText texts = this.regionTexts.get(border.region().id());
        final PacketTextDisplay text = new PacketTextDisplay(
                textLocation, texts.forMember(member), edge.insideX(), edge.insideZ());
        try {
            text.show(player);
        } catch (RuntimeException exception) {
            // If only the spawn packet was delivered, make sure it cannot
            // leave an orphan client-side text entity.
            try {
                text.hide(player);
            } catch (RuntimeException ignored) {
                exception.addSuppressed(ignored);
            }
            throw exception;
        }

        if (!member)
            return new RegionMarker(text, null, false, edge.insideX(), edge.insideZ());

        try {
            final Interaction interaction = player.getWorld().spawn(
                    interactionLocation, Interaction.class, entity -> {
                        entity.setPersistent(false);
                        entity.setVisibleByDefault(false);
                        entity.setInteractionWidth(2.4f);
                        entity.setInteractionHeight(2.0f);
                        entity.setResponsive(true);
                    });
            try {
                player.showEntity(INSTANCE, interaction);
                return new RegionMarker(text, interaction, true, edge.insideX(), edge.insideZ());
            } catch (RuntimeException exception) {
                interaction.remove();
                throw exception;
            }
        } catch (RuntimeException exception) {
            text.hide(player);
            throw exception;
        }
    }

    private void removeRegionMarker(@NotNull Viewer viewer, @NotNull String id) {
        final RegionMarker marker = viewer.markers.remove(id);
        if (marker == null) return;
        final Player player = Bukkit.getPlayer(viewer.playerId);
        if (player != null && player.isOnline()) {
            try {
                marker.text().hide(player);
            } catch (RuntimeException exception) {
                this.logPacketFailure(exception);
            }
            if (marker.interaction() != null)
                player.hideEntity(INSTANCE, marker.interaction());
        }
        if (marker.interaction() != null)
            marker.interaction().remove();
    }

    private void removeAllRegionMarkers(@NotNull Viewer viewer) {
        for (final String id : List.copyOf(viewer.markers.keySet()))
            this.removeRegionMarker(viewer, id);
    }

    @EventHandler
    public void onRightClick(@NotNull PlayerInteractEntityEvent event) {
        if (event.getPlayer().getWorld() != this.planet.getWorldInstance().getBukkitWorld())
            return;

        final Viewer viewer = this.viewers.get(event.getPlayer().getUniqueId());
        if (viewer == null) return;

        for (final var entry : viewer.markers.entrySet()) {
            final RegionMarker marker = entry.getValue();
            if (marker.interaction() == null
                    || !marker.interaction().equals(event.getRightClicked())) continue;

            event.setCancelled(true);
            // The menu is member-only. A stale click can arrive just after
            // membership is revoked but before the next marker refresh.
            if (!this.planet.getPlanetData().getMembersUUIDs(true)
                    .contains(event.getPlayer().getUniqueId())) {
                this.removeRegionMarker(viewer, entry.getKey());
                return;
            }
            if (this.planet.getPlanetData().getUnlockedRegions().contains(entry.getKey())) {
                this.removeRegionMarker(viewer, entry.getKey());
                return;
            }
            if (marker.interaction().getLocation().distanceSquared(event.getPlayer().getLocation()) > 6 * 6)
                return;

            final var prPlayer = INSTANCE.getPlayerManager().getFromCache(event.getPlayer().getUniqueId());
            if (prPlayer == null) return;

            new PlanetRegionUnlockGUI(
                    prPlayer,
                    this.planet.getPlanetId(),
                    entry.getKey()
            ).show(event.getPlayer());
            return;
        }
    }

    private record RegionText(Component memberText, Component visitorText) {
        Component forMember(boolean member) {
            return member ? memberText : visitorText;
        }
    }

    private record RegionMarker(PacketTextDisplay text, @Nullable Interaction interaction,
                                boolean member, double insideX, double insideZ) {
    }

    private record BoundaryPoint(double x, double z, double insideX, double insideZ) {
        double distanceSquaredXZ(@NotNull Location location) {
            final double dx = x - location.getX();
            final double dz = z - location.getZ();
            return dx * dx + dz * dz;
        }
    }

    private record RegionBorder(PlanetRegionConfig region, List<BoundaryPoint> edges) {
        BoundaryPoint closestPoint(@NotNull Location location) {
            BoundaryPoint nearest = null;
            double best = Double.POSITIVE_INFINITY;
            for (final BoundaryPoint edge : edges) {
                final double distance = edge.distanceSquaredXZ(location);
                if (distance >= best) continue;
                nearest = edge;
                best = distance;
            }
            return nearest;
        }
    }
}
