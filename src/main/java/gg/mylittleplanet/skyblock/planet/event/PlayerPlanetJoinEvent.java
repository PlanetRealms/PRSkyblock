package gg.mylittleplanet.skyblock.planet.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player leaves their planet.
 * It is triggered when the player switches to another world or logs out while on their planet.
 */
public class PlayerPlanetJoinEvent extends PlanetPlayerEvent {

    public PlayerPlanetJoinEvent(@NotNull PlanetInstance planetInstance, @NotNull MLPPlayer player) {
        super(planetInstance, player);
    }
}
