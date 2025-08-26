package gg.mylittleplanet.skyblock.pet.entity;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.util.Vector;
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

    // FIXME still needs to be improved
    // First tries to place the pet 3 blocks in front of the player based on horizontal direction
    // If that fails, searches in a spiral pattern for a safe location
    // If still no safe spot, checks for air above the player for flying
    // Falls back to the player's location as a last resort
    // Ensures the pet faces the player from any position
    private static Location getLocation(@NotNull Player owner) {
        final Location playerLoc = owner.getLocation().clone();
        final Location targetLoc = playerLoc.clone();

        // Get the player's direction but ignore vertical component
        final Vector horizontalDirection = new Vector(
                playerLoc.getDirection().getX(),
                0,
                playerLoc.getDirection().getZ()
        ).normalize();

        // Try to spawn 3 blocks in front of player (horizontal direction only)
        targetLoc.add(horizontalDirection.multiply(3));

        // Make sure the location is at the same Y level as the player
        targetLoc.setY(playerLoc.getY());

        // Set the correct yaw to face the player (opposite of player's direction)
        float yaw = playerLoc.getYaw() - 180;
        if (yaw < 0) yaw += 360;
        targetLoc.setYaw(yaw);

        // Check if the location in front is safe
        if (isSafeLocation(owner, targetLoc))
            return targetLoc;

        // Try several positions in a spiral pattern around the player
        for (int radius = 1; radius <= 3; radius++) {
            for (int degrees = 0; degrees < 360; degrees += 45) {
                final double radians = Math.toRadians(degrees);
                final double x = Math.cos(radians) * radius;
                final double z = Math.sin(radians) * radius;

                final Location potential = playerLoc.clone().add(x, 0, z);
                potential.setYaw(calculateYawToFaceLocation(potential, playerLoc));

                if (isSafeLocation(owner, potential))
                    return potential;
            }
        }

        // Check if there's air above/around the player - pet can fly
        for (int y = 1; y <= 2; y++) {
            final Location abovePlayer = playerLoc.clone().add(0, y, 0);
            if (isSafeLocation(owner, abovePlayer)) {
                abovePlayer.setYaw(calculateYawToFaceLocation(abovePlayer, playerLoc));
                return abovePlayer;
            }
        }

        // Worst case: return player's location
        return playerLoc.clone();
    }

    private static boolean isSafeLocation(Player owner, Location location) {
        // Check if the block at the location is passable
        if (!location.getBlock().isPassable())
            return false;

        // Check if the block above is also passable (for entity height)
        if (!location.clone().add(0, 1, 0).getBlock().isPassable())
            return false;

        // Check if there's a solid block below to stand on within a reasonable distance
        final Location below = location.clone();
        final int maxDropDistance = 3; // Maximum blocks the pet can drop down
        boolean foundSolidGround = false;

        for (int i = 0; i <= maxDropDistance; i++) {
            below.subtract(0, 1, 0);
            if (!below.getBlock().isPassable()) {
                foundSolidGround = true;
                break;
            }
        }

        if (!foundSolidGround)
            return false;

        // Make sure location is not too far above the player (max 5 blocks)
        if (location.getY() > location.getWorld().getHighestBlockYAt(location) + 5)
            return false;

        // Check that the Y difference from player isn't too extreme
        return !(Math.abs(location.getY() - owner.getLocation().getY()) > 5);
    }

    // FIXME incorrect and needs to be fixed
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
