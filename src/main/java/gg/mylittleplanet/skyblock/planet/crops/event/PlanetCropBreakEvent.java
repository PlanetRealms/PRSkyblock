package gg.mylittleplanet.skyblock.planet.crops.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player breaks a crop.
 */
@Getter
public class PlanetCropBreakEvent extends PlanetCropEvent {
    private final @NotNull MLPPlayer player;

    public PlanetCropBreakEvent(@NotNull PlanetInstance planetInstance,
                                @NotNull PlanetCropInstance crop,
                                @NotNull MLPPlayer player) {
        super(planetInstance, crop);
        this.player = player;
    }
}
