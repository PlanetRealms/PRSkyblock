package com.planetrealms.skyblock.planet.border;

import com.planetrealms.skyblock.planet.PlanetInstance;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;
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

/**
 * Renders the planet border as nearby, double-sided Deep Tint panels.
 *
 * <p>The panels use a custom item model from the resource pack, not ItemsAdder
 * or ModelEngine at runtime. Nearby segments share their panels between
 * viewers. Short staircase turns may be represented by a single diagonal
 * visual panel, within a bounded deviation of the true border. Heights stay
 * fixed in world coordinates as the player ascends or descends.</p>
 *
 * <p>All Bukkit entity operations must run on the primary server thread.</p>
 */
public final class PlanetBorderEffects {
    private static final NamespacedKey BORDER_MODEL = new NamespacedKey(
            "planetrealms_border", "boundary_shadow"
    );

    // Spawn slightly before the barrier becomes close; keep already-visible
    // sections longer so walking around the threshold does not cause flicker.
    private static final int UPDATE_INTERVAL_TICKS = 5;
    private static final int ENTER_RADIUS = 23;
    private static final int EXIT_RADIUS = 28;
    private static final double MOVEMENT_REFRESH_DISTANCE_SQUARED = 0.5 * 0.5;
    private static final int STATIONARY_REFRESH_TICKS = 40;
    private static final int IDLE_PANEL_RETENTION_TICKS = 40;

    // A straight display may approximate a short staircase of one-block turns.
    // The center line can deviate at most this many blocks from the true border.
    // The physical border and movement checks are never changed.
    private static final int MAX_RUN_LENGTH = 16;
    private static final double MAX_VISUAL_DEVIATION = 0.72;

    // Curved outlines used to exhaust the 14-run cap and leave missing pieces.
    // Simplified outlines typically need substantially fewer segments.
    private static final int MAX_RUNS_PER_PLAYER = 32;
    private static final int MAX_ACTIVE_PANELS = 192;
    private static final double RETAINED_RUN_PRIORITY = 20.0;

    // Render two consecutive world-anchored slices around the viewer.
    // Each slice is one flat panel, not multiple display lines.
    private static final double PANEL_HEIGHT = 6.0;
    private static final float PANEL_DEPTH_SCALE = 1.0f;

    private final @NotNull PlanetInstance planet;
    private final @NotNull ItemStack panelItem;
    private final @NotNull List<Run> runs = new ArrayList<>();
    private final @NotNull Map<Long, List<Integer>> runsByChunk = new HashMap<>();
    private final @NotNull Map<PanelKey, ActivePanel> panels = new HashMap<>();
    private final @NotNull Map<UUID, Viewer> viewers = new HashMap<>();

    private @NotNull PlanetBorder border;
    private @Nullable BukkitTask task;
    private long refreshCount;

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
            Bukkit.getScheduler().runTask(INSTANCE, this::start);
            return;
        }

        if (this.task != null) return;

        this.task = Bukkit.getScheduler().runTaskTimer(
                INSTANCE,
                this::tick,
                0L,
                UPDATE_INTERVAL_TICKS
        );
    }

    public void refreshBorder() {
        // Remote upgrade and planet lifecycle callbacks may be asynchronous.
        // stop() removes entities and therefore must execute synchronously.
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(INSTANCE, this::refreshBorder);
            return;
        }

        this.stop();
        this.border = this.planet.getBorder();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(INSTANCE, this::stop);
            return;
        }

        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }

        for (final ActivePanel panel : this.panels.values()) {
            if (panel.display.isValid())
                panel.display.remove();
        }
        this.panels.clear();
        this.viewers.clear();
    }

    /** Number of shared ItemDisplay entities, including briefly cached idle ones. */
    public int getActivePanelCount() {
        return this.panels.size();
    }

    private @NotNull ItemStack createPanelItem() {
        final ItemStack item = new ItemStack(Material.PAPER);
        final ItemMeta meta = item.getItemMeta();
        meta.setItemModel(BORDER_MODEL);
        item.setItemMeta(meta);
        return item;
    }

    private void tick() {
        this.refreshCount += UPDATE_INTERVAL_TICKS;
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

            iterator.remove();
        }
    }

    private void updatePlayer(@NotNull Player player) {
        final UUID id = player.getUniqueId();
        final Viewer viewer = this.viewers.computeIfAbsent(id, ignored -> new Viewer());
        final Location location = player.getLocation();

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
        final List<Integer> nearby = this.nearbyRuns(location, EXIT_RADIUS);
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
                // Prefer reclaiming invisible unused entities to starving new
                // visible regions when players move to another area.
                if (this.panels.size() >= MAX_ACTIVE_PANELS)
                    this.reclaimIdlePanels();
                if (this.panels.size() >= MAX_ACTIVE_PANELS) continue;

                panel = this.createPanel(world, key);
                if (panel == null) continue;
                this.panels.put(key, panel);
            }

            panel.emptySinceTick = Long.MIN_VALUE;
            panel.viewers.add(id);
            player.showEntity(INSTANCE, panel.display);
            viewer.visible.add(key);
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
                && player.getWorld().equals(panel.display.getWorld()))
            player.hideEntity(INSTANCE, panel.display);

        panel.viewers.remove(id);
        if (!panel.viewers.isEmpty()) return;

        // Hidden-by-default displays are cheap to retain briefly. This prevents
        // expensive entity spawn/despawn churn during rapid movement.
        panel.emptySinceTick = this.refreshCount;
    }

    private void removeExpiredPanels() {
        final Iterator<Map.Entry<PanelKey, ActivePanel>> iterator = this.panels.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<PanelKey, ActivePanel> entry = iterator.next();
            final ActivePanel panel = entry.getValue();
            if (!panel.display.isValid()) {
                for (final UUID viewerId : panel.viewers) {
                    final Viewer viewer = this.viewers.get(viewerId);
                    if (viewer == null) continue;

                    viewer.visible.remove(entry.getKey());
                    viewer.lastRefresh = Long.MIN_VALUE;
                }
                iterator.remove();
                continue;
            }

            if (panel.viewers.isEmpty()
                    && this.refreshCount - panel.emptySinceTick >= IDLE_PANEL_RETENTION_TICKS) {
                panel.display.remove();
                iterator.remove();
            }
        }
    }

    private void reclaimIdlePanels() {
        if (this.panels.size() < MAX_ACTIVE_PANELS) return;

        final Iterator<Map.Entry<PanelKey, ActivePanel>> iterator = this.panels.entrySet().iterator();
        while (iterator.hasNext() && this.panels.size() >= MAX_ACTIVE_PANELS) {
            final ActivePanel panel = iterator.next().getValue();
            if (!panel.viewers.isEmpty()) continue;

            panel.display.remove();
            iterator.remove();
        }
    }

    private @Nullable ActivePanel createPanel(@NotNull World world, @NotNull PanelKey key) {
        final Run run = this.runs.get(key.runIndex());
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

        final ItemDisplay display = world.spawn(spawn, ItemDisplay.class, entity -> {
            entity.setVisibleByDefault(false);
            entity.setPersistent(false);
            entity.setGravity(false);
            entity.setInvulnerable(true);
            entity.setItemStack(this.panelItem.clone());
            entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
            entity.setBillboard(Display.Billboard.FIXED);
            entity.setShadowRadius(0);
            entity.setShadowStrength(0);
            entity.setViewRange(1.6f);
            entity.setTransformation(new Transformation(
                    translation,
                    rotation,
                    scale,
                    new Quaternionf()
            ));
            entity.setDisplayWidth(cullingWidth);
            entity.setDisplayHeight((float) PANEL_HEIGHT + 1.0f);
        });

        return new ActivePanel(display);
    }

    /**
     * Follow the validated, connected outline and replace small stair steps
     * with straight visual chords. A tolerance below one block avoids large
     * shortcuts while drastically reducing entity count near curved corners.
     */
    private void indexBorder() {
        this.runs.clear();
        this.runsByChunk.clear();

        final List<PlanetBorder.BlockPosition> blocks = this.border.blocks();
        if (blocks.isEmpty()) return;

        final List<PlanetBorder.BlockPosition> outline = new ArrayList<>(blocks.size() + 1);
        final PlanetBorder.BlockPosition first = blocks.getFirst();
        PlanetBorder.BlockPosition current = first;
        PlanetBorder.BlockPosition previous = null;

        // Border validation guarantees one single cardinally connected loop.
        // Traverse it to preserve ordering even if the JSON was unordered.
        do {
            outline.add(current);
            PlanetBorder.BlockPosition next = null;
            final int x = current.x();
            final int z = current.z();
            final int[][] neighbors = {
                    {x + 1, z}, {x, z + 1}, {x - 1, z}, {x, z - 1}
            };
            for (final int[] neighbor : neighbors) {
                final PlanetBorder.BlockPosition candidate = new PlanetBorder.BlockPosition(
                        neighbor[0], neighbor[1]
                );
                if (!candidate.equals(previous) && this.border.isBorder(neighbor[0], neighbor[1])) {
                    next = candidate;
                    break;
                }
            }
            if (next == null || outline.size() > blocks.size())
                throw new IllegalArgumentException("Planet border outline is not one closed loop");

            previous = current;
            current = next;
        } while (!current.equals(first));

        if (outline.size() != blocks.size())
            throw new IllegalArgumentException("Planet border contains disconnected columns");
        outline.add(first);

        int index = 0;
        while (index < outline.size() - 1) {
            int furthest = index + 1;
            final int maxEnd = Math.min(outline.size() - 1, index + MAX_RUN_LENGTH);
            for (int end = index + 2; end <= maxEnd; end++) {
                if (this.withinDeviation(outline, index, end))
                    furthest = end;
            }

            final PlanetBorder.BlockPosition from = outline.get(index);
            final PlanetBorder.BlockPosition to = outline.get(furthest);
            this.registerRun(new Run(
                    from.x() + 0.5, from.z() + 0.5,
                    to.x() + 0.5, to.z() + 0.5
            ));
            index = furthest;
        }
    }

    /** All intervening border centers must lie near the proposed straight line. */
    private boolean withinDeviation(
            @NotNull List<PlanetBorder.BlockPosition> outline,
            int start,
            int end
    ) {
        final PlanetBorder.BlockPosition from = outline.get(start);
        final PlanetBorder.BlockPosition to = outline.get(end);
        final double vx = (double) to.x() - from.x();
        final double vz = (double) to.z() - from.z();
        final double lengthSquared = vx * vx + vz * vz;
        if (lengthSquared == 0) return false;
        final double toleranceSquared = MAX_VISUAL_DEVIATION * MAX_VISUAL_DEVIATION;

        for (int i = start + 1; i < end; i++) {
            final PlanetBorder.BlockPosition point = outline.get(i);
            final double px = (double) point.x() - from.x();
            final double pz = (double) point.z() - from.z();
            final double t = Math.max(0.0, Math.min(1.0, (px * vx + pz * vz) / lengthSquared));
            final double dx = px - t * vx;
            final double dz = pz - t * vz;
            if (dx * dx + dz * dz > toleranceSquared)
                return false;
        }
        return true;
    }

    /** A diagonal run is registered in every chunk that its bounding box crosses. */
    private void registerRun(@NotNull Run run) {
        final int index = this.runs.size();
        this.runs.add(run);

        final int minChunkX = ((int) Math.floor(Math.min(run.startX(), run.endX()))) >> 4;
        final int maxChunkX = ((int) Math.floor(Math.max(run.startX(), run.endX()))) >> 4;
        final int minChunkZ = ((int) Math.floor(Math.min(run.startZ(), run.endZ()))) >> 4;
        final int maxChunkZ = ((int) Math.floor(Math.max(run.startZ(), run.endZ()))) >> 4;

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                this.runsByChunk.computeIfAbsent(
                        chunkKey(chunkX, chunkZ), ignored -> new ArrayList<>()
                ).add(index);
            }
        }
    }

    private @NotNull List<Integer> nearbyRuns(@NotNull Location location, int radius) {
        final int x = location.getBlockX();
        final int z = location.getBlockZ();
        final int minChunkX = (x - radius) >> 4;
        final int maxChunkX = (x + radius) >> 4;
        final int minChunkZ = (z - radius) >> 4;
        final int maxChunkZ = (z + radius) >> 4;
        final Set<Integer> indices = new HashSet<>();

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                indices.addAll(this.runsByChunk.getOrDefault(
                        chunkKey(chunkX, chunkZ), List.of()
                ));
            }
        }

        final double radiusSquared = (double) radius * radius;
        indices.removeIf(index -> this.runs.get(index).distanceSquared(location) > radiusSquared);
        return new ArrayList<>(indices);
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private record PanelKey(int runIndex, int band) {
    }

    private static final class ActivePanel {
        private final @NotNull ItemDisplay display;
        private final @NotNull Set<UUID> viewers = new HashSet<>();
        private long emptySinceTick = Long.MIN_VALUE;

        private ActivePanel(@NotNull ItemDisplay display) {
            this.display = display;
        }
    }

    private static final class Viewer {
        private final @NotNull Set<PanelKey> visible = new HashSet<>();
        private final @NotNull Set<Integer> selectedRuns = new HashSet<>();
        private double lastX = Double.NaN;
        private double lastZ = Double.NaN;
        private int centerBand = Integer.MIN_VALUE;
        private int neighborBand = Integer.MIN_VALUE;
        private long lastRefresh = Long.MIN_VALUE;
    }

    private record Run(double startX, double startZ, double endX, double endZ) {
        private double length() {
            return Math.hypot(this.endX - this.startX, this.endZ - this.startZ);
        }

        private double distanceSquared(@NotNull Location location) {
            final double vx = this.endX - this.startX;
            final double vz = this.endZ - this.startZ;
            final double lengthSquared = vx * vx + vz * vz;
            final double px = location.getX() - this.startX;
            final double pz = location.getZ() - this.startZ;
            final double t = Math.max(0.0, Math.min(1.0, (px * vx + pz * vz) / lengthSquared));
            final double dx = px - t * vx;
            final double dz = pz - t * vz;
            return dx * dx + dz * dz;
        }
    }
}
