package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;
/**
 * Called when a player breaks a block in a planet.
 */
@Getter
@Setter
public class PlayerPlanetBlockBreakEvent extends PlanetPlayerEvent implements Cancellable {
    private final @NotNull Block block;
    private boolean dropItems;
    private boolean cancelled = false;

    public PlayerPlanetBlockBreakEvent(@NotNull PlanetInstance planetInstance,
                                       @NotNull MLPPlayer player,
                                       @NotNull Block block,
                                       boolean dropItems) {
        super(planetInstance, player);
        this.block = block;
        this.dropItems = dropItems;
    }
}
