package gg.mylittleplanet.skyblock.player.pet.entity;

import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.Material;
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
            entity.setAgeLock(true);
            entity.setInvulnerable(true);
            entity.setSilent(true);
            entity.setBaby();
            entity.setInvisible(true);

            // TODO set proper equipment here
            entity.getEquipment().setHelmet(new ItemBuilder(Material.FEATHER).customModel(1544).build());

            entity.setCollidable(false);
            entity.setRemoveWhenFarAway(false);
            // important because otherwise the entity just wants to face south
            // https://www.spigotmc.org/threads/direction-yaw-and-pitch-not-working.50972/
            entity.setBodyYaw(location.getYaw());
            System.out.println("[PetEntity] Pet entity created with ID: " + entity.getEntityId());
        });
    }

    // First tries to place the pet 3 blocks in front of the player based on horizontal direction
    // If that fails, searches in a spiral pattern for a safe location
    // If still no safe spot, checks for air above the player for flying
    // Falls back to the player's location as a last resort
    // Ensures the pet faces the player from any position
    private static Location getLocation(@NotNull Player owner) {
        final Location playerLoc = owner.getLocation().clone();
        System.out.println("[PetEntity] Player location: " + formatLocation(playerLoc));

        // Get the player's direction but ignore vertical component
        final Vector horizontalDirection = new Vector(
                playerLoc.getDirection().getX(),
                0,
                playerLoc.getDirection().getZ()
        ).normalize();
        System.out.println("[PetEntity] Player horizontal direction: " + horizontalDirection);

        // Try different distances in front of the player (from 3 blocks down to 1)
        for (int distance = 3; distance >= 1; distance--) {
            Location targetLoc = playerLoc.clone();
            Vector directionVector = horizontalDirection.clone().multiply(distance);
            targetLoc.add(directionVector);

            // Make sure the location is at the same Y level as the player
            targetLoc.setY(playerLoc.getY());

            // Set the correct yaw to face the player (opposite of player's direction)
            targetLoc.setYaw(calculateYawToFaceLocation(targetLoc, playerLoc));

            System.out.println("[PetEntity] Checking " + distance + " blocks in front: " + formatLocation(targetLoc));

            // Check if the location is safe
            if (isSafeLocation(owner, targetLoc)) {
                System.out.println("[PetEntity] Found safe location at distance " + distance);
                adjustLocationToGround(targetLoc);
                return targetLoc;
            }

            // Check one block up from this position
            Location upPosition = targetLoc.clone().add(0, 1, 0);
            System.out.println("[PetEntity] Checking one block up at distance " + distance + ": " + formatLocation(upPosition));
            if (isSafeLocation(owner, upPosition)) {
                System.out.println("[PetEntity] Found safe location one block up at distance " + distance);
                adjustLocationToGround(upPosition);
                return upPosition;
            }

            // Check one block down from this position
            Location downPosition = targetLoc.clone().add(0, -1, 0);
            System.out.println("[PetEntity] Checking one block down at distance " + distance + ": " + formatLocation(downPosition));
            if (isSafeLocation(owner, downPosition)) {
                System.out.println("[PetEntity] Found safe location one block down at distance " + distance);
                adjustLocationToGround(downPosition);
                return downPosition;
            }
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
                    adjustLocationToGround(potential);
                    return potential;
                }
            }
        }

        // Worst case: return player's location
        System.out.println("[PetEntity] No safe location found, using player location as fallback");
        return playerLoc.clone();
    }

    private static void adjustLocationToGround(Location location) {
        // Find the first non-passable block below the location
        Location below = location.clone();

        // Check if there's a solid block directly below
        below.subtract(0, 1, 0);
        if (!below.getBlock().isPassable()) {
            // Block directly below is solid, we're good
            System.out.println("[PetEntity] Location is already on solid ground");
            return;
        }

        // Not directly on ground, this isn't a safe location
        System.out.println("[PetEntity] Location is not directly on solid ground, adjusting");
        location.setY(below.getY() + 1);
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

        // Check if there's a solid block DIRECTLY below to stand on (no fall distance)
        Location below = location.clone().subtract(0, 1, 0);
        boolean hasSolidGround = !below.getBlock().isPassable();
        System.out.println("[PetEntity] Has solid ground directly below? " + hasSolidGround);
        if (!hasSolidGround)
            return false;

        // Make sure location is not too high above the player (max 1 block higher)
        boolean notTooHigh = location.getY() <= owner.getLocation().getY() + 1;
        System.out.println("[PetEntity] Location Y: " + location.getY() +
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

        System.out.println("[PetEntity] Calculated yaw: " + yaw + " (from: " +
                formatLocation(from) + ", to: " + formatLocation(to) + ")");
        return (float) yaw;
    }

    private static String formatLocation(Location loc) {
        return String.format("(%.2f, %.2f, %.2f, yaw: %.2f)",
                loc.getX(), loc.getY(), loc.getZ(), loc.getYaw());
    }
}