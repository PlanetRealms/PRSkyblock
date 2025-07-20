package gg.mylittleplanet.skyblock.planet.remote.planet.event.player;

import gg.mylittleplanet.skyblock.planet.data.PlanetWarp;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sets a warp on a remote planet.
 * This event is used to notify the remote server that a player has set a specific warp point on the planet.
 */
@Getter
public class RemotePlanetPlayerSetWarpEvent extends RemotePlanetPlayerEvent {
    private final @NotNull PlanetWarp planetWarp;

    public RemotePlanetPlayerSetWarpEvent(@NotNull RemotePlanetData planetData,
                                          @NotNull UUID playerId,
                                          @NotNull PlanetWarp planetWarp) {
        super(planetData, playerId);
        this.planetWarp = planetWarp;
    }
}
