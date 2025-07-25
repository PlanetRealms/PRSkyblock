package gg.mylittleplanet.skyblock.database.type;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents a location in the Minecraft world, including world name, coordinates, yaw, and pitch.
 * This is used for Location object serialization and deserialization in the database.
 * The normal {@link Location} object is not used because that requires World instance to be present at deserialization time,
 * while here we just have the world name as a string.
 */
public record LocationData(@Nullable String worldName, float x, float y, float z, float yaw, float pitch) {

    public @NotNull Location toBukkitLocation() {
        return new Location(
                worldName != null ? Bukkit.getWorld(worldName) : null,
                x, y, z, yaw, pitch
        );
    }

    public static @NotNull LocationData fromBukkitLocation(@NotNull Location location) {
        return new LocationData(
                location.getWorld() != null ? location.getWorld().getName() : null,
                (float) location.getX(),
                (float) location.getY(),
                (float) location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
    }
}
