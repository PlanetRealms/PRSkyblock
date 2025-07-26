package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player dies on a planet
 */
public class PlayerPlanetDiedEvent extends PlanetPlayerEvent {

    public PlayerPlanetDiedEvent(@NotNull PlanetInstance planetInstance, @NotNull MLPPlayer player) {
        super(planetInstance, player);
    }
}
