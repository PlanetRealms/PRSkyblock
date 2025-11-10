package gg.mylittleplanet.skyblock.planet.crops.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.event.PlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public abstract class PlanetCropEvent extends PlanetEvent {
    private final @NotNull PlanetCropInstance crop;

    public PlanetCropEvent(@NotNull PlanetInstance planetInstance, @NotNull PlanetCropInstance crop) {
        super(planetInstance);
        this.crop = crop;
    }
}
