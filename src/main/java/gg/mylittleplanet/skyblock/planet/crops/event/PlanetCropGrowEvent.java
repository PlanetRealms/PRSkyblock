package gg.mylittleplanet.skyblock.planet.crops.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a crop grows.
 */
public class PlanetCropGrowEvent extends PlanetCropEvent {

    public PlanetCropGrowEvent(@NotNull PlanetInstance planetInstance, @NotNull PlanetCropInstance crop) {
        super(planetInstance, crop);
    }
}
