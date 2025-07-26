package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player leaves their planet.
 * It is triggered when the player switches to another world or logs out while on their planet world.
 */
@Getter
public class PlayerPlanetLeaveEvent extends PlanetPlayerEvent {
    private final @NotNull Location lastPlayerLocation;

    public PlayerPlanetLeaveEvent(@NotNull PlanetInstance planetInstance,
                                  @NotNull MLPPlayer player,
                                  @NotNull Location lastPlayerLocation) {
        super(planetInstance, player);
        this.lastPlayerLocation = lastPlayerLocation;
    }
}
