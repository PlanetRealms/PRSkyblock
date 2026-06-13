package com.planetrealms.skyblock.planet.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a planet is shutdown. Meaning it's no longer in use by anyone and will be saved to the database.
 */
public class PlanetShutdownEvent extends PlanetEvent {

    public PlanetShutdownEvent(@NotNull PlanetInstance planetInstance) {
        super(planetInstance);
    }
}
