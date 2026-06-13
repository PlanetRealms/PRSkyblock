package com.planetrealms.skyblock.planet.event.player;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.PRPlayer;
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
                                       @NotNull PRPlayer player,
                                       @NotNull Block block,
                                       @NotNull Block blockAgainst) {
        super(planetInstance, player);
        this.block = block;
        this.blockAgainst = blockAgainst;
    }
}
