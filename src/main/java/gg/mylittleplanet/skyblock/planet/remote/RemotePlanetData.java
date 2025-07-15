package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents a limited view of planet data, primarily used for sending data about the planet
 * to other servers or clients without sending the entire planet data.
 */
public record RemotePlanetData(@NotNull UUID planetId, boolean hasPublicWarp) {

    public static @NotNull RemotePlanetData of(@NotNull PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static @NotNull RemotePlanetData of(@NotNull PlanetData planetData) {
        return new RemotePlanetData(
                planetData.getPlanetId(),
                planetData.getPlanetWarp() != null
        );
    }
}
