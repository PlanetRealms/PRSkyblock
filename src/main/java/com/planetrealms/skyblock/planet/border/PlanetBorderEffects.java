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
 * or ModelEngine at runtime. Each straight, chunk-local border run shares
 * its panels between viewers. Heights are aligned to fixed world coordinates,
 * so panels do not move when players ascend or descend.</p>
 *
 * <p>All Bukkit entity operations must run on the primary server thread.</p>
 */
public final class PlanetBorderEffects {
    private static final NamespacedKey BORDER_MODEL = new NamespacedKey(
            "planetrealms_border", "boundary_shadow"
    );

    private static final int UPDATE_INTERVAL_TICKS = 10;
    private static final int HORIZONTAL_RADIUS = 18;
    private static final int MAX_RUN_LENGTH = 16;
    private static final int MAX_RUNS_PER_PLAYER = 12;
    private static final int MAX_ACTIVE_PANELS = 160;
    private static final int PERIODIC_REFRESHES = 4;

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
        if (this.task != null) return;

        this.task = Bukkit.getScheduler().runTaskTimer(
                INSTANCE,
                this::tick,
                0L,
                UPDATE_INTERVAL_TICKS
        );
    }

    public void refreshBorder() {
        this.stop();
        this.border = this.planet.getBorder();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }

        this.panels.values().forEach(panel -> panel.display.remove());
        this.panels.clear();
        this.viewers.clear();
    }

    /** Number of actual shared ItemDisplay entities, useful for profiling. */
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
        this.refreshCount++;
        this.removeInvalidPanels();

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
        final int x = location.getBlockX();
        final int z = location.getBlockZ();

        // Always show the world-anchored slice containing the viewer plus the
        // neighboring slice that extends farther in the direction of view.
        // Neither panel moves when the player changes height.
        final int centerBand = (int) Math.floor(location.getY() / PANEL_HEIGHT);
        final double positionInBand = location.getY() - centerBand * PANEL_HEIGHT;
        final int neighborBand = positionInBand < PANEL_HEIGHT / 2.0
                ? centerBand - 1
                : centerBand + 1;

        if (viewer.lastRefresh != Long.MIN_VALUE
                && viewer.x == x && viewer.z == z
                && viewer.centerBand == centerBand
                && viewer.neighborBand == neighborBand
                && this.refreshCount - viewer.lastRefresh < PERIODIC_REFRESHES)
            return;

        viewer.x = x;
        viewer.z = z;
        viewer.centerBand = centerBand;
        viewer.neighborBand = neighborBand;
        viewer.lastRefresh = this.refreshCount;

        final List<Integer> nearby = this.nearbyRuns(location);
        nearby.sort(Comparator.comparingDouble(index -> this.runs.get(index).distanceSquared(location)));

        final Set<PanelKey> wanted = new HashSet<>();
        final World world = player.getWorld();
        final int limit = Math.min(nearby.size(), MAX_RUNS_PER_PLAYER);

        for (int i = 0; i < limit; i++) {
            final int runIndex = nearby.get(i);

            for (final int band : new int[]{centerBand, neighborBand}) {
                final double bottomY = band * PANEL_HEIGHT;
                if (bottomY + PANEL_HEIGHT <= world.getMinHeight()
                        || bottomY >= world.getMaxHeight())
                    continue;

                wanted.add(new PanelKey(runIndex, band));
            }
        }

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
                if (this.panels.size() >= MAX_ACTIVE_PANELS) continue;

                panel = this.createPanel(world, key);
                if (panel == null) continue;
                this.panels.put(key, panel);
            }

            panel.viewers.add(id);
            player.showEntity(INSTANCE, panel.display);
            viewer.visible.add(key);
        }
    }

    private void release(@Nullable Player player, @NotNull UUID id, @NotNull PanelKey key) {
        final ActivePanel panel = this.panels.get(key);
        if (panel == null) return;

        if (player != null && player.isOnline()
                && player.getWorld().equals(panel.display.getWorld()))
            player.hideEntity(INSTANCE, panel.display);

        panel.viewers.remove(id);
        if (!panel.viewers.isEmpty()) return;

        panel.display.remove();
        this.panels.remove(key);
    }

    private void removeInvalidPanels() {
        final Iterator<Map.Entry<PanelKey, ActivePanel>> iterator = this.panels.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<PanelKey, ActivePanel> entry = iterator.next();
            if (entry.getValue().display.isValid()) continue;

            for (final UUID viewerId : entry.getValue().viewers) {
                final Viewer viewer = this.viewers.get(viewerId);
                if (viewer == null) continue;

                viewer.visible.remove(entry.getKey());
                viewer.lastRefresh = Long.MIN_VALUE;
            }

            iterator.remove();
        }
    }

    private @Nullable ActivePanel createPanel(@NotNull World world, @NotNull PanelKey key) {
        final Run run = this.runs.get(key.runIndex());
        if (!world.isChunkLoaded(run.x() >> 4, run.z() >> 4)) return null;

        // Position the entity at the middle of the merged straight run.
        // Centering permits tight display culling instead of a huge bounding box.
        final double halfLength = run.length() / 2.0;
        double centerX = run.x() + 0.5 + (run.east() ? halfLength : 0);
        double centerZ = run.z() + 0.5 + (run.east() ? 0 : halfLength);

        // Keep the origin inside the already-loaded starting chunk when the
        // geometric center lands exactly on the following chunk boundary.
        if (run.east() && ((int) Math.floor(centerX) >> 4) != (run.x() >> 4))
            centerX = Math.nextDown(centerX);
        if (!run.east() && ((int) Math.floor(centerZ) >> 4) != (run.z() >> 4))
            centerZ = Math.nextDown(centerZ);

        final double centerY = key.band() * PANEL_HEIGHT + PANEL_HEIGHT / 2.0;
        final Location spawn = new Location(world, centerX, centerY, centerZ);

        // The supplied model is centered in X/Y and lies in its local XY plane.
        // Rotate that plane 90 degrees to follow north/south border runs.
        final Quaternionf rotation = run.east()
                ? new Quaternionf()
                : new Quaternionf().rotationY((float) (-Math.PI / 2.0));
        final Vector3f scale = new Vector3f(run.length(), (float) PANEL_HEIGHT, PANEL_DEPTH_SCALE);
        final Vector3f translation = run.east()
                ? new Vector3f((float) (run.x() + 0.5 + halfLength - centerX), 0, 0)
                : new Vector3f(0, 0, (float) (run.z() + 0.5 + halfLength - centerZ));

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
            entity.setDisplayWidth(run.length() + 1.0f);
            entity.setDisplayHeight((float) PANEL_HEIGHT + 1.0f);
        });

        return new ActivePanel(display);
    }

    /** Precompute the chunk-local straight runs once for each unlocked outline. */
    private void indexBorder() {
        this.runs.clear();
        this.runsByChunk.clear();

        final Map<Integer, List<Integer>> eastByZ = new HashMap<>();
        final Map<Integer, List<Integer>> southByX = new HashMap<>();

        for (final PlanetBorder.BlockPosition block : this.border.blocks()) {
            if (this.border.isBorder(block.x() + 1, block.z()))
                eastByZ.computeIfAbsent(block.z(), ignored -> new ArrayList<>()).add(block.x());

            if (this.border.isBorder(block.x(), block.z() + 1))
                southByX.computeIfAbsent(block.x(), ignored -> new ArrayList<>()).add(block.z());
        }

        this.addRuns(eastByZ, true);
        this.addRuns(southByX, false);
    }

    private void addRuns(@NotNull Map<Integer, List<Integer>> groups, boolean east) {
        for (final Map.Entry<Integer, List<Integer>> entry : groups.entrySet()) {
            final int constant = entry.getKey();
            final List<Integer> positions = entry.getValue();
            positions.sort(Integer::compareTo);

            int index = 0;
            while (index < positions.size()) {
                final int start = positions.get(index);
                int next = index + 1;

                while (next < positions.size()
                        && positions.get(next) == positions.get(next - 1) + 1
                        && next - index < MAX_RUN_LENGTH
                        && (positions.get(next) >> 4) == (start >> 4))
                    next++;

                final int length = next - index;
                this.registerRun(east
                        ? new Run(true, start, constant, length)
                        : new Run(false, constant, start, length));
                index = next;
            }
        }
    }

    private void registerRun(@NotNull Run run) {
        final int index = this.runs.size();
        this.runs.add(run);

        final long first = chunkKey(run.x() >> 4, run.z() >> 4);
        final int endX = run.x() + (run.east() ? run.length() : 0);
        final int endZ = run.z() + (run.east() ? 0 : run.length());
        final long last = chunkKey(endX >> 4, endZ >> 4);

        this.runsByChunk.computeIfAbsent(first, ignored -> new ArrayList<>()).add(index);
        if (first != last)
            this.runsByChunk.computeIfAbsent(last, ignored -> new ArrayList<>()).add(index);
    }

    private @NotNull List<Integer> nearbyRuns(@NotNull Location location) {
        final int x = location.getBlockX();
        final int z = location.getBlockZ();
        final int minChunkX = (x - HORIZONTAL_RADIUS) >> 4;
        final int maxChunkX = (x + HORIZONTAL_RADIUS) >> 4;
        final int minChunkZ = (z - HORIZONTAL_RADIUS) >> 4;
        final int maxChunkZ = (z + HORIZONTAL_RADIUS) >> 4;
        final Set<Integer> indices = new HashSet<>();

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                indices.addAll(this.runsByChunk.getOrDefault(
                        chunkKey(chunkX, chunkZ), List.of()
                ));
            }
        }

        final double radiusSquared = (double) HORIZONTAL_RADIUS * HORIZONTAL_RADIUS;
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

        private ActivePanel(@NotNull ItemDisplay display) {
            this.display = display;
        }
    }

    private static final class Viewer {
        private final @NotNull Set<PanelKey> visible = new HashSet<>();
        private int x = Integer.MIN_VALUE;
        private int z = Integer.MIN_VALUE;
        private int centerBand = Integer.MIN_VALUE;
        private int neighborBand = Integer.MIN_VALUE;
        private long lastRefresh = Long.MIN_VALUE;
    }

    private record Run(boolean east, int x, int z, int length) {
        private double distanceSquared(@NotNull Location location) {
            final double startX = this.x + 0.5;
            final double startZ = this.z + 0.5;
            final double endX = startX + (this.east ? this.length : 0);
            final double endZ = startZ + (this.east ? 0 : this.length);
            final double closestX = Math.max(startX, Math.min(location.getX(), endX));
            final double closestZ = Math.max(startZ, Math.min(location.getZ(), endZ));
            final double dx = location.getX() - closestX;
            final double dz = location.getZ() - closestZ;
            return dx * dx + dz * dz;
        }
    }
}
