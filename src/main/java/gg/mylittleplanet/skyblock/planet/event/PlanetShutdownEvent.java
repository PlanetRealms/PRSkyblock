package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import org.jetbrains.annotations.NotNull;

public class PlanetShutdownEvent extends PlanetEvent {

    public PlanetShutdownEvent(@NotNull PlanetInstance planetInstance) {
        super(planetInstance);
    }
}
