package gg.mylittleplanet.skyblock.pet.entity;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetEntity {

    public static @NotNull Mob spawnNew(@NotNull Player owner) {
        final Location location = getLocation(owner);
        return location.getWorld().spawn(location, Pig.class, CreatureSpawnEvent.SpawnReason.CUSTOM, entity -> {
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);
            entity.setCollidable(false);
        });
    }

    // First tries to place the pet in front of the player
    // If that fails, searches in a spiral pattern for a safe location
    // If still no safe spot, checks for air above the player for flying
    // Falls back to the player's location as a last resort
    // Ensures the pet faces the player from any position
    private static Location getLocation(@NotNull Player owner) {
        final Location playerLoc = owner.getLocation().clone();
        final Location targetLoc = playerLoc.clone();

        // Try to spawn 2 blocks in front of player
        targetLoc.add(playerLoc.getDirection().normalize().multiply(2));

        // Set the correct yaw to face the player (opposite of player's direction)
        float yaw = playerLoc.getYaw() - 180;
        if (yaw < 0) yaw += 360;
        targetLoc.setYaw(yaw);

        // Check if the location in front is safe
        if (isSafeLocation(targetLoc))
            return targetLoc;

        // Try several positions in a spiral pattern around the player
        for (int radius = 1; radius <= 3; radius++) {
            for (int degrees = 0; degrees < 360; degrees += 45) {
                final double radians = Math.toRadians(degrees);
                final double x = Math.cos(radians) * radius;
                final double z = Math.sin(radians) * radius;

                final Location potential = playerLoc.clone().add(x, 0, z);
                potential.setYaw(calculateYawToFaceLocation(potential, playerLoc));

                if (isSafeLocation(potential))
                    return potential;
            }
        }

        // Check if there's air above/around the player - pet can fly
        for (int y = 1; y <= 2; y++) {
            final Location abovePlayer = playerLoc.clone().add(0, y, 0);
            if (abovePlayer.getBlock().isPassable()) {
                abovePlayer.setYaw(calculateYawToFaceLocation(abovePlayer, playerLoc));
                return abovePlayer;
            }
        }

        // Worst case: return player's location
        return playerLoc.clone();
    }

    private static boolean isSafeLocation(Location location) {
        // Check if the blocks at and above the location are passable
        return location.getBlock().isPassable() &&
                location.clone().add(0, 1, 0).getBlock().isPassable();
    }

    private static float calculateYawToFaceLocation(Location from, Location to) {
        // Calculate direction vector components
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();

        // Calculate angle in radians and convert to degrees
        double yaw = Math.toDegrees(Math.atan2(dz, dx));

        // Adjust to Minecraft's yaw system (90 degrees off and inverted)
        yaw = yaw + 90;

        // Normalize to 0-360 range
        while (yaw < 0) yaw += 360;
        while (yaw > 360) yaw -= 360;

        return (float) yaw;
    }
}
