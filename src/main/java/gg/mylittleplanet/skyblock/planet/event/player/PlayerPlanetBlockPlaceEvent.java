package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player places a block in a planet.
 */
@Getter
@Setter
public class PlayerPlanetBlockPlaceEvent extends PlanetPlayerEvent implements Cancellable {
    private final @NotNull Block block;
    private final @NotNull Block blockAgainst;
    private boolean cancelled;

    public PlayerPlanetBlockPlaceEvent(@NotNull PlanetInstance planetInstance,
                                       @NotNull MLPPlayer player,
                                       @NotNull Block block,
                                       @NotNull Block blockAgainst) {
        super(planetInstance, player);
        this.block = block;
        this.blockAgainst = blockAgainst;
    }
}
