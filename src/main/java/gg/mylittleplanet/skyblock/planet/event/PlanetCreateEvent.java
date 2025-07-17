package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import org.jetbrains.annotations.NotNull;

public class PlanetCreateEvent extends PlanetEvent {

    public PlanetCreateEvent(@NotNull PlanetInstance planetInstance) {
        super(planetInstance);
    }
}
