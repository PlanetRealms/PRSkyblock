package gg.mylittleplanet.skyblock.database.type;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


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
