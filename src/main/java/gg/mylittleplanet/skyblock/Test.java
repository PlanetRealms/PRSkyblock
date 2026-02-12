package gg.mylittleplanet.skyblock;

import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME remove (just for testing)
public class Test {

    public Test() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timerAsync(INSTANCE, 0, 20, ctx -> {
//            System.out.println("DB PLAYERS = " + INSTANCE.getPlayerManager().getAllDatabasePlayers());
//            System.out.println("ONLINE PLAYERS = " + INSTANCE.getPlayerManager().getOnlinePlayers(true));
//            System.out.println("REMOTE PLANETS = " + INSTANCE.getRemotePlanetManager().getMap());
//            System.out.println("PLANET DATA = " + INSTANCE.getPlanetDataManager().getMap());

            System.out.println("INVITES MANAGER = " + INSTANCE.getPlanetInvitesManager().getSet());

            Bukkit.getOnlinePlayers().forEach(player -> {
                final var planetInstance = INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
                if (planetInstance == null) return;
                final var planetBox = planetInstance.getRegionBox();
                spawnParticleOutline(player, planetBox, player.getWorld());
            });
        }));
    }

    private void spawnParticleOutline(Player player, BoundingBox planetBox, World world) {
        // Get min and max coordinates
        double minX = planetBox.getMinX();
        double minY = planetBox.getMinY();
        double minZ = planetBox.getMinZ();
        double maxX = planetBox.getMaxX();
        double maxY = planetBox.getMaxY();
        double maxZ = planetBox.getMaxZ();

        // Particle spacing (every 0.5 blocks)
        double spacing = 0.5;

        // Define the 8 corner points of the bounding box
        Vector[] corners = {
                // Bottom corners
                new Vector(minX, minY, minZ), // 0: min corner
                new Vector(maxX, minY, minZ), // 1: +X
                new Vector(maxX, minY, maxZ), // 2: +X, +Z
                new Vector(minX, minY, maxZ), // 3: +Z
                // Top corners
                new Vector(minX, maxY, minZ), // 4: +Y
                new Vector(maxX, maxY, minZ), // 5: +X, +Y
                new Vector(maxX, maxY, maxZ), // 6: max corner
                new Vector(minX, maxY, maxZ)  // 7: +Y, +Z
        };

        // Define the 12 edges as pairs of corner indices
        int[][] edges = {
                // Bottom face edges
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                // Top face edges
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                // Vertical edges
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };

        // Spawn particles along each edge
        for (int[] edge : edges) {
            Vector start = corners[edge[0]];
            Vector end = corners[edge[1]];

            spawnParticlesAlongLine(player, world, start, end, spacing);
        }
    }

    private void spawnParticlesAlongLine(Player player, World world, Vector start, Vector end, double spacing) {
        // Calculate direction vector and distance
        Vector direction = end.clone().subtract(start);
        double distance = direction.length();

        // Normalize direction for stepping
        direction.normalize();

        // Calculate number of particles needed
        int particleCount = (int) Math.ceil(distance / spacing);

        // Spawn particles along the line
        for (int i = 0; i <= particleCount; i++) {
            double step = Math.min(i * spacing, distance);
            Vector particlePos = start.clone().add(direction.clone().multiply(step));

            Location particleLocation = new Location(world, particlePos.getX(), particlePos.getY(), particlePos.getZ());

            // Spawn particle visible to the specific player
            player.spawnParticle(Particle.FLAME, particleLocation, 1, 0, 0, 0, 0);
        }
    }

    // For Redstone particles with custom color:
    private void spawnRedstoneParticle(Player player, Location location) {
        Particle.DustOptions dustOptions = new Particle.DustOptions(org.bukkit.Color.LIME, 1.0f);
        player.spawnParticle(Particle.DUST, location, 1, dustOptions);
    }

    // Performance optimization: Limit particles for distant players
    private void spawnParticleOutlineOptimized(Player player, BoundingBox planetBox, World world) {
        // Check distance to player before spawning particles
        Vector playerPos = player.getLocation().toVector();
        Vector boxCenter = planetBox.getCenter();
        double distanceToPlayer = playerPos.distance(boxCenter);

        // Only spawn particles if player is within reasonable range (e.g., 100 blocks)
        if (distanceToPlayer > 100) {
            return;
        }

        // Adjust particle spacing based on distance (less particles when farther)
        double spacing = Math.max(0.5, distanceToPlayer / 50.0);

        // Rest of the particle spawning code...
        // (same as spawnParticleOutline method above)
    }

}
