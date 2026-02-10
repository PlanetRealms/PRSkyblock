package gg.mylittleplanet.skyblock.planet.remote.event.player.tag;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is fired when a player removes the tag of a remote planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
public class RemotePlanetPlayerRemovePlanetTagEvent extends RemotePlanetPlayerEvent {
    private final @NotNull String targetServer;

    public RemotePlanetPlayerRemovePlanetTagEvent(@NotNull UUID planetId,
                                                  @NotNull UUID playerId,
                                                  @NotNull String targetServer) {
        super(planetId, playerId);
        this.targetServer = targetServer;
    }
}
