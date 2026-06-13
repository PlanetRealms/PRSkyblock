package com.planetrealms.skyblock.planet.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a planet is loaded from the database
 */
public class PlanetLoadEvent extends PlanetEvent {

    public PlanetLoadEvent(@NotNull PlanetInstance planetInstance) {
        super(planetInstance);
    }
}
