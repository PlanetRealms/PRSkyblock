package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.CustomCrop;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetCropGrowEvent extends PlanetEvent {

    private final @NotNull CustomCrop crop;
    public PlanetCropGrowEvent(@NotNull PlanetInstance planetInstance, @NotNull CustomCrop crop) {
        super(planetInstance);
        this.crop = crop;
    }
}
