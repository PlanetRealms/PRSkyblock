package com.planetrealms.skyblock.planet.crops.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import org.jetbrains.annotations.NotNull;

public class PlanetCropGrowEvent extends PlanetCropEvent {

    public PlanetCropGrowEvent(@NotNull PlanetInstance planetInstance, @NotNull PlanetCropInstance crop) {
        super(planetInstance, crop);
    }
}
