package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a new planet is created.
 * It is used to initialize the planet instance and set up its data.
 */
public class PlanetCreateEvent extends PlanetEvent {

    public PlanetCreateEvent(@NotNull PlanetInstance planetInstance) {
        super(planetInstance);
    }
}
