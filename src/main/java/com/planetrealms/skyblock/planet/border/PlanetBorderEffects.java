package com.planetrealms.skyblock.planet.border;

import com.planetrealms.skyblock.planet.PlanetInstance;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Renders stacked, horizontal particle lines along nearby planet border
 * segments. Rendering is player-specific and follows the viewer's Y level.
 * No border entities are spawned, and nothing needs to be persisted.
 */
public final class PlanetBorderEffects {
    private final @NotNull PlanetInstance planet;
    private final @NotNull Map<Long, List<PlanetBorder.BlockPosition>> columnsByChunk = new HashMap<>();
    private @Nullable BukkitTask task;
    private @NotNull PlanetBorder border;
    private @NotNull PlanetBorderVisuals visuals;

    public PlanetBorderEffects(@NotNull PlanetInstance planet) {
        this.planet = planet;
        this.border = planet.getBorder();
        this.visuals = this.border.visuals();
        this.indexBorder();
    }

    public void start() {
        if (this.task != null) return;

        this.task = Bukkit.getScheduler().runTaskTimer(
                INSTANCE, this::tick, 0L, this.visuals.intervalTicks()
        );
    }

    /** Switch to the new border and its effects after a planet level upgrade. */
    public void refreshBorder() {
        this.stop();
        this.border = this.planet.getBorder();
        this.visuals = this.border.visuals();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (this.task == null) return;

        this.task.cancel();
        this.task = null;
    }

    private void tick() {
        if (!this.visuals.particlesEnabled()) return;

        final World world = this.planet.getWorldInstance().getBukkitWorld();
        for (final Player player : world.getPlayers())
            this.spawnParticles(player, player.getLocation());
    }

    /**
     * Follow the connected X/Z outline with multiple horizontal particle
     * bands stacked vertically around the player's current Y position.
     * Neighboring border cells share one segment, which is drawn only once.
     */
    private void spawnParticles(@NotNull Player player, @NotNull Location location) {
        final World world = player.getWorld();
        final int samples = Math.max(1, (int) Math.ceil(1.0 / this.visuals.particleSpacing()));
        final double centerY = location.getY() + this.visuals.particleYOffset();
        final double firstOffset = (this.visuals.verticalLines() - 1) * this.visuals.verticalSpacing() / 2.0;

        for (final PlanetBorder.BlockPosition block : this.nearby(location, this.visuals.particleRadius())) {
            final boolean east = this.border.isBorder(block.x() + 1, block.z());
            final boolean south = this.border.isBorder(block.x(), block.z() + 1);
            if (!east && !south) continue;

            for (int line = 0; line < this.visuals.verticalLines(); line++) {
                final double y = centerY - firstOffset + line * this.visuals.verticalSpacing();
                if (y < world.getMinHeight() || y >= world.getMaxHeight()) continue;

                if (east)
                    this.spawnSegment(player, block.x(), block.z(), 1, 0, y, samples);

                if (south)
                    this.spawnSegment(player, block.x(), block.z(), 0, 1, y, samples);
            }
        }
    }

    private void spawnSegment(
            @NotNull Player player,
            int x,
            int z,
            int dx,
            int dz,
            double y,
            int samples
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

    /** Index the outline in chunks so players do not scan the full border. */
    private void indexBorder() {
        this.columnsByChunk.clear();

        for (final PlanetBorder.BlockPosition block : this.border.blocks()) {
            final long key = chunkKey(block.x() >> 4, block.z() >> 4);
            this.columnsByChunk.computeIfAbsent(key, _ -> new ArrayList<>()).add(block);
        }
    }

    private @NotNull List<PlanetBorder.BlockPosition> nearby(
            @NotNull Location location,
            int radius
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
                    final long dx = (long) entry.x() - x;
                    final long dz = (long) entry.z() - z;
                    if (dx * dx + dz * dz <= radiusSquared)
                        found.add(entry);
                }
            }
        }

        return found;
    }

    private static long chunkKey(int x, int z) {
        return ((long) x << 32) ^ (z & 0xffffffffL);
    }
}
