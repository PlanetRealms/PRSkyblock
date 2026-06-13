package com.planetrealms.skyblock.planet.event.player;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player leaves a planet. Can be any planet, not just the one he's a member of.
 * It is triggered when the player switches to another world or logs out while on their planet world.
 */
@Getter
public class PlayerPlanetLeaveEvent extends PlanetPlayerEvent {
    private final @NotNull LocationData lastPlayerLocation;

    public PlayerPlanetLeaveEvent(@NotNull PlanetInstance planetInstance,
                                  @NotNull PRPlayer player,
                                  @NotNull LocationData lastPlayerLocation) {
        super(planetInstance, player);
        this.lastPlayerLocation = lastPlayerLocation;
    }
}
