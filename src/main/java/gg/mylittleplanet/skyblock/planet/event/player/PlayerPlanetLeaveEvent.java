package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player leaves a planet. Can be any planet, not just the one he's a member of.
 * It is triggered when the player switches to another world or logs out while on their planet world.
 */
// FIXME check this and other events are actually ran on server shutdown
//      It does not - probably need to handle some stuff on shutdown.
@Getter
public class PlayerPlanetLeaveEvent extends PlanetPlayerEvent {
    private final @NotNull LocationData lastPlayerLocation;

    public PlayerPlanetLeaveEvent(@NotNull PlanetInstance planetInstance,
                                  @NotNull MLPPlayer player,
                                  @NotNull LocationData lastPlayerLocation) {
        super(planetInstance, player);
        this.lastPlayerLocation = lastPlayerLocation;
    }
}
