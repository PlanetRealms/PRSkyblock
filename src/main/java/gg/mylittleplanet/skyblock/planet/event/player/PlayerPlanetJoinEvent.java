package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player joins a planet world. Can be any planet, not just the one he's a member of.
 */
public class PlayerPlanetJoinEvent extends PlanetPlayerEvent {

    public PlayerPlanetJoinEvent(@NotNull PlanetInstance planetInstance, @NotNull MLPPlayer player) {
        super(planetInstance, player);
    }
}
