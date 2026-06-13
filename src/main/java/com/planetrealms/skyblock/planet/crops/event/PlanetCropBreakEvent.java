package com.planetrealms.skyblock.planet.crops.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetCropBreakEvent extends PlanetCropEvent {
    private final @NotNull PRPlayer player;

    public PlanetCropBreakEvent(@NotNull PlanetInstance planetInstance,
                                @NotNull PlanetCropInstance crop,
                                @NotNull PRPlayer player) {
        super(planetInstance, crop);
        this.player = player;
    }
}
