package com.planetrealms.skyblock.planet.border;

import com.planetrealms.skyblock.planet.PlanetInstance;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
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
 * Renders a repeating, double-striped particle border around the current
 * planet. The pattern is fixed in world space, while the visible sections
 * are selected relative to each player's location.
 *
 * <p>Keeping the stripe heights anchored to the world prevents particles
 * from visually sliding or overlapping when a player ascends or descends.</p>
 */
public final class PlanetBorderEffects {
    private static final int RENDER_INTERVAL_TICKS = 10;
    private static final int HORIZONTAL_RADIUS = 10;
    private static final double VERTICAL_RADIUS = 5;
    private static final double HORIZONTAL_SPACING = 0.5;

    // Two thin lines form each band, followed by a noticeably larger gap.
    private static final double BAND_SPACING = 3.0;
    private static final double BAND_OFFSET_Y = 0.5;
    private static final double SECOND_LINE_OFFSET = 0.22;

    private static final Particle.DustOptions PRIMARY_DUST = new Particle.DustOptions(
            Color.fromRGB(0x45D7C8),
            0.8f
    );
    private static final Particle.DustOptions HIGHLIGHT_DUST = new Particle.DustOptions(
            Color.fromRGB(0x9AF5E6),
            0.65f
    );

    private final @NotNull PlanetInstance planet;
    private final @NotNull Map<Long, List<PlanetBorder.BlockPosition>> columnsByChunk = new HashMap<>();
    private @Nullable BukkitTask task;
    private @NotNull PlanetBorder border;

    public PlanetBorderEffects(@NotNull PlanetInstance planet) {
        this.planet = planet;
        this.border = planet.getBorder();
        this.indexBorder();
    }

    public void start() {
        if (this.task != null) return;

        this.task = Bukkit.getScheduler().runTaskTimer(
                INSTANCE,
                this::tick,
                0L,
                RENDER_INTERVAL_TICKS
        );
    }

    /** Update the active border outline after a planet level upgrade. */
    public void refreshBorder() {
        this.stop();
        this.border = this.planet.getBorder();
        this.indexBorder();
        this.start();
    }

    public void stop() {
        if (this.task == null) return;

        this.task.cancel();
        this.task = null;
    }

    private void tick() {
        final World world = this.planet.getWorldInstance().getBukkitWorld();

        for (final Player player : world.getPlayers())
            this.spawnParticles(player, player.getLocation());
    }

    private void spawnParticles(@NotNull Player player, @NotNull Location location) {
        final World world = player.getWorld();
        final double minY = Math.max(world.getMinHeight(), location.getY() - VERTICAL_RADIUS);
        final double maxY = Math.min(world.getMaxHeight() - 1, location.getY() + VERTICAL_RADIUS);

        // Heights depend only on world coordinates, never on the player's Y.
        final int firstBand = (int) Math.ceil((minY - BAND_OFFSET_Y) / BAND_SPACING);
        final int lastBand = (int) Math.floor((maxY - SECOND_LINE_OFFSET - BAND_OFFSET_Y) / BAND_SPACING);
        if (firstBand > lastBand) return;

        final int samples = (int) Math.ceil(1.0 / HORIZONTAL_SPACING);

        for (final PlanetBorder.BlockPosition block : this.nearby(location, HORIZONTAL_RADIUS)) {
            // Each cardinal segment is drawn exactly once, avoiding duplicates.
            final boolean east = this.border.isBorder(block.x() + 1, block.z());
            final boolean south = this.border.isBorder(block.x(), block.z() + 1);

            if (!east && !south) continue;

            for (int band = firstBand; band <= lastBand; band++) {
                final double y = band * BAND_SPACING + BAND_OFFSET_Y;

                if (east)
                    this.spawnDoubleLine(player, block.x(), block.z(), 1, 0, y, samples);

                if (south)
                    this.spawnDoubleLine(player, block.x(), block.z(), 0, 1, y, samples);
            }
        }
    }

    private void spawnDoubleLine(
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
            final double particleX = x + 0.5 + dx * fraction;
            final double particleZ = z + 0.5 + dz * fraction;

            player.spawnParticle(
                    Particle.DUST,
                    particleX, y, particleZ,
                    1, 0, 0, 0, 0,
                    PRIMARY_DUST
            );

            player.spawnParticle(
                    Particle.DUST,
                    particleX, y + SECOND_LINE_OFFSET, particleZ,
                    1, 0, 0, 0, 0,
                    HIGHLIGHT_DUST
            );
        }
    }

    /** Spatial index keeps nearby particle rendering independent of border size. */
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
        // Include the preceding border column so segments crossing the radius
        // boundary do not abruptly disappear.
        final int lookupRadius = radius + 1;
        final int minChunkX = (x - lookupRadius) >> 4;
        final int maxChunkX = (x + lookupRadius) >> 4;
        final int minChunkZ = (z - lookupRadius) >> 4;
        final int maxChunkZ = (z + lookupRadius) >> 4;
        final long radiusSquared = (long) lookupRadius * lookupRadius;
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
