package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import org.jetbrains.annotations.NotNull;

public class PlanetLoadEvent extends PlanetEvent {

    public PlanetLoadEvent(@NotNull PlanetInstance planetInstance) {
        super(planetInstance);
    }
}
