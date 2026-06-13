package com.planetrealms.skyblock.planet.crops.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.event.PlanetEvent;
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
