package com.planetrealms.skyblock.planet.border;

import com.planetrealms.skyblock.planet.PlanetInstance;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Display;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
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
 * Renders the current planet border only for nearby viewers. No border entity
 * is persistent or visible to other players. All Bukkit operations run on the
 * primary thread; effects are torn down on border changes and world shutdown.
 */
public final class PlanetBorderEffects {
    private final @NotNull PlanetInstance planet;
    private final @NotNull Map<UUID, Viewer> viewers = new HashMap<>();
    private final @NotNull Map<Long, List<PlanetBorder.BlockPosition>> columnsByChunk = new HashMap<>();
    private @Nullable BukkitTask task;
    private @NotNull PlanetBorder border;
    private @NotNull PlanetBorderVisuals visuals;
    private @NotNull ItemStack item;

    public PlanetBorderEffects(@NotNull PlanetInstance planet) {
        this.planet = planet;
        this.border = planet.getBorder();
        this.visuals = this.border.visuals();
        this.item = this.createItem();
        this.indexBorder();
    }

    public void start() {
        if (this.task != null) return;

        this.task = Bukkit.getScheduler().runTaskTimer(
                INSTANCE, this::tick, 0L, this.visuals.intervalTicks()
        );
    }

    /** Refresh the configured visuals and remove displays from the old border. */
    public void refreshBorder() {
        this.stop();
        this.border = this.planet.getBorder();
        this.visuals = this.border.visuals();
        this.item = this.createItem();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (this.task != null) {
            this.task.cancel();
            this.task = null;
        }

        this.viewers.values().forEach(Viewer::clear);
        this.viewers.clear();
    }

    private @NotNull ItemStack createItem() {
        if (this.visuals.item() == null)
            return new ItemStack(Material.BARRIER);

        return this.visuals.item().clone().builder().build();
    }

    private void tick() {
        final World world = this.planet.getWorldInstance().getBukkitWorld();
        final Set<UUID> present = new HashSet<>();

        for (final Player player : world.getPlayers()) {
            present.add(player.getUniqueId());
            final Location location = player.getLocation();

            if (this.visuals.particlesEnabled())
                this.spawnParticles(player, location);

            if (this.visuals.displaysEnabled())
                this.updateDisplays(player, location);
        }

        final Iterator<Map.Entry<UUID, Viewer>> iterator = this.viewers.entrySet().iterator();
        while (iterator.hasNext()) {
            final Map.Entry<UUID, Viewer> entry = iterator.next();
            if (!present.contains(entry.getKey()) || !this.visuals.displaysEnabled()) {
                entry.getValue().clear();
                iterator.remove();
            }
        }
    }

    /**
     * Draw each cardinal segment exactly once, forming continuous horizontal
     * lines around the border at the player's current height.
     */
    private void spawnParticles(@NotNull Player player, @NotNull Location location) {
        final int radiusSquared = this.visuals.particleRadius() * this.visuals.particleRadius();
        final int playerX = location.getBlockX();
        final int playerZ = location.getBlockZ();
        final double y = location.getY() + this.visuals.particleYOffset();
        final int samples = Math.max(1, (int) Math.ceil(1.0 / this.visuals.particleSpacing()));

        for (final PlanetBorder.BlockPosition block : this.nearby(location, this.visuals.particleRadius())) {
            final long dx = (long) block.x() - playerX;
            final long dz = (long) block.z() - playerZ;
            if (dx * dx + dz * dz > radiusSquared)
                continue;

            if (this.border.isBorder(block.x() + 1, block.z()))
                this.spawnSegment(player, block.x(), block.z(), 1, 0, y, samples);

            if (this.border.isBorder(block.x(), block.z() + 1))
                this.spawnSegment(player, block.x(), block.z(), 0, 1, y, samples);
        }
    }

    private void spawnSegment(
            @NotNull Player player, int x, int z, int dx, int dz, double y, int samples
    ) {
        for (int sample = 0; sample < samples; sample++) {
            final double fraction = (double) sample / samples;
            player.spawnParticle(
                    this.visuals.particle(),
                    x + 0.5 + dx * fraction,
                    y,
                    z + 0.5 + dz * fraction,
                    1, 0, 0, 0, 0
            );
        }
    }

    private void updateDisplays(@NotNull Player player, @NotNull Location location) {
        final int playerX = location.getBlockX();
        final int playerZ = location.getBlockZ();
        final int radiusSquared = this.visuals.displayRadius() * this.visuals.displayRadius();
        final List<PlanetBorder.BlockPosition> nearby = new ArrayList<>();

        for (final PlanetBorder.BlockPosition block : this.nearby(location, this.visuals.displayRadius())) {
            final long dx = (long) block.x() - playerX;
            final long dz = (long) block.z() - playerZ;
            if (dx * dx + dz * dz <= radiusSquared)
                nearby.add(block);
        }

        final Viewer viewer = this.viewers.computeIfAbsent(player.getUniqueId(), _ -> new Viewer());
        nearby.sort(Comparator.comparingLong(block -> this.distanceSquared(block, playerX, playerZ)));

        final Set<PlanetBorder.BlockPosition> wanted = new HashSet<>();
        for (int i = 0; i < Math.min(nearby.size(), this.visuals.maxDisplays()); i++)
            wanted.add(nearby.get(i));

        final Iterator<Map.Entry<PlanetBorder.BlockPosition, ItemDisplay>> iterator =
                viewer.displays.entrySet().iterator();

        while (iterator.hasNext()) {
            final Map.Entry<PlanetBorder.BlockPosition, ItemDisplay> entry = iterator.next();
            if (!wanted.contains(entry.getKey()) || !entry.getValue().isValid()) {
                entry.getValue().remove();
                iterator.remove();
            }
        }

        // Update on block-Y changes rather than teleporting entities for every
        // fractional movement of the player.
        final int yLevel = location.getBlockY();
        final double displayY = yLevel + this.visuals.displayYOffset();

        if (viewer.yLevel != yLevel) {
            for (final Map.Entry<PlanetBorder.BlockPosition, ItemDisplay> entry : viewer.displays.entrySet()) {
                final PlanetBorder.BlockPosition block = entry.getKey();
                entry.getValue().teleport(new Location(
                        player.getWorld(), block.x() + 0.5, displayY, block.z() + 0.5
                ));
            }
            viewer.yLevel = yLevel;
        }

        for (final PlanetBorder.BlockPosition block : wanted) {
            if (viewer.displays.containsKey(block)) continue;

            final Location spawn = new Location(
                    player.getWorld(), block.x() + 0.5, displayY, block.z() + 0.5
            );

            final ItemDisplay display = player.getWorld().spawn(spawn, ItemDisplay.class, entity -> {
                entity.setVisibleByDefault(false);
                entity.setPersistent(false);
                entity.setGravity(false);
                entity.setInvulnerable(true);
                entity.setItemStack(this.item.clone());
                entity.setItemDisplayTransform(ItemDisplay.ItemDisplayTransform.FIXED);
                entity.setBillboard(Display.Billboard.CENTER);
                final float scale = this.visuals.displayScale();
                entity.setTransformation(new Transformation(
                        new Vector3f(),
                        new Quaternionf(),
                        new Vector3f(scale, scale, scale),
                        new Quaternionf()
                ));
            });

            player.showEntity(INSTANCE, display);
            viewer.displays.put(block, display);
        }
    }

    /** Build a spatial index once per border instead of scanning every column per player. */
    private void indexBorder() {
        this.columnsByChunk.clear();
        for (final PlanetBorder.BlockPosition block : this.border.blocks()) {
            final long key = chunkKey(block.x() >> 4, block.z() >> 4);
            this.columnsByChunk.computeIfAbsent(key, _ -> new ArrayList<>()).add(block);
        }
    }

    private @NotNull List<PlanetBorder.BlockPosition> nearby(
            @NotNull Location location, int radius
    ) {
        final int x = location.getBlockX();
        final int z = location.getBlockZ();
        final int minChunkX = (x - radius) >> 4;
        final int maxChunkX = (x + radius) >> 4;
        final int minChunkZ = (z - radius) >> 4;
        final int maxChunkZ = (z + radius) >> 4;
        final long radiusSquared = (long) radius * radius;
        final List<PlanetBorder.BlockPosition> found = new ArrayList<>();

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                final List<PlanetBorder.BlockPosition> entries =
                        this.columnsByChunk.get(chunkKey(chunkX, chunkZ));
                if (entries == null) continue;

                for (final PlanetBorder.BlockPosition entry : entries) {
                    if (this.distanceSquared(entry, x, z) <= radiusSquared)
                        found.add(entry);
                }
            }
        }

        return found;
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }

    private long distanceSquared(@NotNull PlanetBorder.BlockPosition block, int x, int z) {
        final long dx = (long) block.x() - x;
        final long dz = (long) block.z() - z;
        return dx * dx + dz * dz;
    }

    private static final class Viewer {
        private final Map<PlanetBorder.BlockPosition, ItemDisplay> displays = new HashMap<>();
        private int yLevel = Integer.MIN_VALUE;

        private void clear() {
            this.displays.values().forEach(ItemDisplay::remove);
            this.displays.clear();
        }
    }
}
