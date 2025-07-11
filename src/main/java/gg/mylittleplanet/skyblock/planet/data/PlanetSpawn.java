package gg.mylittleplanet.skyblock.planet.data;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

public record PlanetSpawn(float x, float y, float z, float yaw, float pitch) {

    public static @NotNull PlanetSpawn fromLocation(@NotNull Location location) {
        return new PlanetSpawn(
                (float) location.getX(),
                (float) location.getY(),
                (float) location.getZ(),
                location.getYaw(),
                location.getPitch()
        );
    }
}
