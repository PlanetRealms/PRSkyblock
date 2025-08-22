package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player places a block in a planet.
 */
@Getter
public class PlayerPlanetBlockPlaceEvent extends PlanetPlayerEvent {
    private final @NotNull Block block;

    public PlayerPlanetBlockPlaceEvent(@NotNull PlanetInstance planetInstance,
                                       @NotNull MLPPlayer player,
                                       @NotNull Block block) {
        super(planetInstance, player);
        this.block = block;
    }
}
