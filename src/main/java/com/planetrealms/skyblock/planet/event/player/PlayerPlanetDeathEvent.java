package com.planetrealms.skyblock.planet.event.player;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player dies on a planet
 */
public class PlayerPlanetDeathEvent extends PlanetPlayerEvent {

    public PlayerPlanetDeathEvent(@NotNull PlanetInstance planetInstance, @NotNull PRPlayer player) {
        super(planetInstance, player);
    }
}
