package gg.mylittleplanet.skyblock.player.pet.entity;

import gg.mylittleplanet.skyblock.entity.ModelEngineMob;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

@UtilityClass
public class PetEntity {

    public static @NotNull Mob spawnNew(@NotNull Player owner) {
        final Location location = getLocation(owner);
        return ModelEngineMob.newEntity(location.getWorld(), location, Pig.class, entity -> {
            entity.setAgeLock(true);
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);

            entity.setCollidable(false);
            entity.setRemoveWhenFarAway(false);
            // important because otherwise the entity just wants to face south
            // https://www.spigotmc.org/threads/direction-yaw-and-pitch-not-working.50972/
            entity.setBodyYaw(location.getYaw());
        });
    }

    // First tries to place the pet 3 blocks in front of the player based on horizontal direction
    // If that fails, searches in a spiral pattern for a safe location
    // If still no safe spot, checks for air above the player for flying
    // Falls back to the player's location as a last resort
    // Ensures the pet faces the player from any position
    private static Location getLocation(@NotNull Player owner) {
        final Location playerLoc = owner.getLocation().clone();

        // Get the player's direction but ignore vertical component
        final Vector horizontalDirection = new Vector(
                playerLoc.getDirection().getX(),
                0,
                playerLoc.getDirection().getZ()
        ).normalize();

        // Try different distances in front of the player (from 3 blocks down to 1)
        for (int distance = 3; distance >= 1; distance--) {
            Location targetLoc = playerLoc.clone();
            Vector directionVector = horizontalDirection.clone().multiply(distance);
            targetLoc.add(directionVector);

            // Make sure the location is at the same Y level as the player
            targetLoc.setY(playerLoc.getY());

            // Set the correct yaw to face the player (opposite of player's direction)
            targetLoc.setYaw(calculateYawToFaceLocation(targetLoc, playerLoc));

            // Check if the location is safe
            if (isSafeLocation(owner, targetLoc)) {
                adjustLocationToGround(targetLoc);
                return targetLoc;
            }

            // Check one block up from this position
            Location upPosition = targetLoc.clone().add(0, 1, 0);
            if (isSafeLocation(owner, upPosition)) {
                adjustLocationToGround(upPosition);
                return upPosition;
            }

            // Check one block down from this position
            Location downPosition = targetLoc.clone().add(0, -1, 0);
            if (isSafeLocation(owner, downPosition)) {
                adjustLocationToGround(downPosition);
                return downPosition;
            }
        }

        // Try several positions in a spiral pattern around the player
        for (int radius = 1; radius <= 3; radius++) {
            for (int degrees = 0; degrees < 360; degrees += 45) {
                final double radians = Math.toRadians(degrees);
                final double x = Math.cos(radians) * radius;
                final double z = Math.sin(radians) * radius;

                final Location potential = playerLoc.clone().add(x, 0, z);
                potential.setYaw(calculateYawToFaceLocation(potential, playerLoc));

                if (isSafeLocation(owner, potential)) {
                    adjustLocationToGround(potential);
                    return potential;
                }
            }
        }

        // Worst case: return player's location
        return playerLoc.clone();
    }

    private static void adjustLocationToGround(Location location) {
        // Find the first non-passable block below the location
        Location below = location.clone();

        // Check if there's a solid block directly below
        below.subtract(0, 1, 0);
        if (!below.getBlock().isPassable()) {
            // Block directly below is solid, we're good
            return;
        }

        // Not directly on ground, this isn't a safe location
        location.setY(below.getY() + 1);
    }

    private static boolean isSafeLocation(Player owner, Location location) {
        // Check if the block at the location is passable
        boolean isPassable = location.getBlock().isPassable();
        if (!isPassable)
            return false;

        // Check if the block above is also passable (for entity height)
        boolean isAbovePassable = location.clone().add(0, 1, 0).getBlock().isPassable();
        if (!isAbovePassable)
            return false;

        // Check if there's a solid block DIRECTLY below to stand on (no fall distance)
        Location below = location.clone().subtract(0, 1, 0);
        boolean hasSolidGround = !below.getBlock().isPassable();
        if (!hasSolidGround)
            return false;

        // Make sure location is not too high above the player (max 1 block higher)
        boolean notTooHigh = location.getY() <= owner.getLocation().getY() + 1;
        if (!notTooHigh)
            return false;

        // Check that the Y difference from player isn't too extreme
        double yDiff = Math.abs(location.getY() - owner.getLocation().getY());
        boolean acceptableYDiff = yDiff <= 5;
        return acceptableYDiff;
    }

    private static float calculateYawToFaceLocation(Location from, Location to) {
        // Calculate direction vector components
        final double dx = to.getX() - from.getX();
        final double dz = to.getZ() - from.getZ();

        // Calculate angle in radians and convert to degrees
        // Math.atan2 takes (y, x) but we want to compute based on (x, z) in Minecraft coords
        double yaw = Math.toDegrees(Math.atan2(-dx, dz));

        // Normalize to Minecraft's -180 to 180 system
        while (yaw > 180) yaw -= 360;
        while (yaw <= -180) yaw += 360;

        return (float) yaw;
    }
}