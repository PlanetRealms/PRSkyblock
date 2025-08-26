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
        System.out.println("[PetEntity] Spawning new pet for player: " + owner.getName());
        final Location location = getLocation(owner);
        System.out.println("[PetEntity] Final pet location: " + formatLocation(location));
        return location.getWorld().spawn(location, Pig.class, CreatureSpawnEvent.SpawnReason.CUSTOM, entity -> {
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);
            entity.setCollidable(false);
            System.out.println("[PetEntity] Pet entity created with ID: " + entity.getEntityId());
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
        System.out.println("[PetEntity] Player location: " + formatLocation(playerLoc));

        // Get the player's direction but ignore vertical component
        final Vector horizontalDirection = new Vector(
                playerLoc.getDirection().getX(),
                0,
                playerLoc.getDirection().getZ()
        ).normalize();
        System.out.println("[PetEntity] Player horizontal direction: " + horizontalDirection);

        // Try to spawn 3 blocks in front of player (horizontal direction only)
        targetLoc.add(horizontalDirection.multiply(3));

        // Make sure the location is at the same Y level as the player
        targetLoc.setY(playerLoc.getY());

        // Set the correct yaw to face the player (opposite of player's direction)
        float yaw = playerLoc.getYaw() - 180;
        if (yaw < 0) yaw += 360;
        targetLoc.setYaw(yaw);
        System.out.println("[PetEntity] Initial target location (3 blocks in front): " + formatLocation(targetLoc));

        // Check if the location in front is safe
        boolean isSafe = isSafeLocation(owner, targetLoc);
        System.out.println("[PetEntity] Front location safe? " + isSafe);
        if (isSafe)
            return targetLoc;

        // Check one block up from initial position
        final Location upPosition = targetLoc.clone().add(0, 1, 0);
        System.out.println("[PetEntity] Checking one block up: " + formatLocation(upPosition));
        if (isSafeLocation(owner, upPosition)) {
            System.out.println("[PetEntity] Found safe location one block up!");
            return upPosition;
        }

        // Check one block down from initial position
        final Location downPosition = targetLoc.clone().add(0, -1, 0);
        System.out.println("[PetEntity] Checking one block down: " + formatLocation(downPosition));
        if (isSafeLocation(owner, downPosition)) {
            System.out.println("[PetEntity] Found safe location one block down!");
            return downPosition;
        }

        // Try several positions in a spiral pattern around the player
        System.out.println("[PetEntity] Trying spiral pattern locations...");
        for (int radius = 1; radius <= 3; radius++) {
            for (int degrees = 0; degrees < 360; degrees += 45) {
                final double radians = Math.toRadians(degrees);
                final double x = Math.cos(radians) * radius;
                final double z = Math.sin(radians) * radius;

                final Location potential = playerLoc.clone().add(x, 0, z);
                potential.setYaw(calculateYawToFaceLocation(potential, playerLoc));

                System.out.println("[PetEntity] Checking spiral location - radius: " + radius +
                        ", degrees: " + degrees + ", coords: " + formatLocation(potential));

                if (isSafeLocation(owner, potential)) {
                    System.out.println("[PetEntity] Found safe spiral location!");
                    return potential;
                }
            }
        }

        // Check if there's air above/around the player - pet can fly
        System.out.println("[PetEntity] Checking locations above player...");
        for (int y = 1; y <= 2; y++) {
            final Location abovePlayer = playerLoc.clone().add(0, y, 0);
            System.out.println("[PetEntity] Checking above player at y+" + y + ": " + formatLocation(abovePlayer));
            if (isSafeLocation(owner, abovePlayer)) {
                abovePlayer.setYaw(calculateYawToFaceLocation(abovePlayer, playerLoc));
                System.out.println("[PetEntity] Found safe location above player!");
                return abovePlayer;
            }
        }

        // Worst case: return player's location
        System.out.println("[PetEntity] No safe location found, using player location as fallback");
        return playerLoc.clone();
    }

    private static boolean isSafeLocation(Player owner, Location location) {
        // Check if the block at the location is passable
        boolean isPassable = location.getBlock().isPassable();
        System.out.println("[PetEntity] Location passable? " + isPassable);
        if (!isPassable)
            return false;

        // Check if the block above is also passable (for entity height)
        boolean isAbovePassable = location.clone().add(0, 1, 0).getBlock().isPassable();
        System.out.println("[PetEntity] Block above passable? " + isAbovePassable);
        if (!isAbovePassable)
            return false;

        // Check if there's a solid block below to stand on within a reasonable distance
        final Location below = location.clone();
        final int maxDropDistance = 3; // Maximum blocks the pet can drop down
        boolean foundSolidGround = false;
        int dropDistance = 0;

        for (int i = 0; i <= maxDropDistance; i++) {
            below.subtract(0, 1, 0);
            if (!below.getBlock().isPassable()) {
                foundSolidGround = true;
                dropDistance = i;
                break;
            }
        }

        System.out.println("[PetEntity] Found solid ground? " + foundSolidGround +
                (foundSolidGround ? " (drop distance: " + dropDistance + ")" : ""));
        if (!foundSolidGround)
            return false;

        // Make sure location is not too far above the player (max 5 blocks)
        int highestBlock = location.getWorld().getHighestBlockYAt(location);
        boolean notTooHigh = location.getY() <= highestBlock + 5;
        System.out.println("[PetEntity] Location Y: " + location.getY() +
                ", Highest block Y: " + highestBlock +
                ", Not too high? " + notTooHigh);
        if (!notTooHigh)
            return false;

        // Check that the Y difference from player isn't too extreme
        double yDiff = Math.abs(location.getY() - owner.getLocation().getY());
        boolean acceptableYDiff = yDiff <= 5;
        System.out.println("[PetEntity] Y difference from player: " + yDiff +
                ", Acceptable? " + acceptableYDiff);
        return acceptableYDiff;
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

        System.out.println("[PetEntity] Calculated yaw: " + yaw + " (from: " +
                formatLocation(from) + ", to: " + formatLocation(to) + ")");
        return (float) yaw;
    }

    private static String formatLocation(Location loc) {
        return String.format("(%.2f, %.2f, %.2f, yaw: %.2f)",
                loc.getX(), loc.getY(), loc.getZ(), loc.getYaw());
    }
}