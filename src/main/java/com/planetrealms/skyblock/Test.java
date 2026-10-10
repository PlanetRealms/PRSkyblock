package com.planetrealms.skyblock;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

// FIXME remove (just for testing): later replaced with custom-model entities.
public class Test {
    private static final int HORIZONTAL_RADIUS = 20;
    private static final int VERTICAL_RADIUS = 8;

    public Test() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timer(INSTANCE, 0, 20, ctx -> {
            Bukkit.getOnlinePlayers().forEach(player -> {
                final var planetInstance = INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
                if (planetInstance == null) return;
                this.spawnBorderParticles(player, planetInstance.getPlanetData().getPlanetBorder());
            });
        }));
    }

    private void spawnBorderParticles(Player player, PlanetBorder border) {
        final World world = player.getWorld();
        final int playerX = player.getLocation().getBlockX();
        final int playerY = player.getLocation().getBlockY();
        final int playerZ = player.getLocation().getBlockZ();
        final int minY = Math.max(world.getMinHeight(), playerY - VERTICAL_RADIUS);
        final int maxY = Math.min(world.getMaxHeight() - 1, playerY + VERTICAL_RADIUS);
        final int radiusSquared = HORIZONTAL_RADIUS * HORIZONTAL_RADIUS;

        // Border columns cover all world Y values. Only nearby visible pieces
        // are rendered to avoid spawning particles across the full world height.
        for (final PlanetBorder.BlockPosition block : border.getBlocks()) {
            final long dx = (long) block.x() - playerX;
            final long dz = (long) block.z() - playerZ;
            if (dx * dx + dz * dz > radiusSquared)
                continue;

            for (int y = minY; y <= maxY; y++)
                player.spawnParticle(Particle.FLAME, block.x() + 0.5, y + 0.5, block.z() + 0.5,
                        1, 0, 0, 0, 0);
        }
    }
}
