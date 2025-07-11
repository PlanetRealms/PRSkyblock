package gg.mylittleplanet.skyblock.planet.data;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public record PlanetWarp(float x, float y, float z, float yaw, float pitch) {

    public static @NotNull PlanetWarp fromLocation(@NotNull Location location) {
        return new PlanetWarp(
                (float) location.getX(),
                (float) location.getY(),
                (float) location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
    }
}
