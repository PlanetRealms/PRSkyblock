package gg.mylittleplanet.skyblock.planet.remote.event.player.tag;

import gg.mylittleplanet.skyblock.planet.remote.event.player.RemotePlanetPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * This event is fired when a player changes or sets a planet tag on a remote planet.
 * It is used to notify the server about the change so that it can update the planet's data accordingly.
 */
@Getter
public class RemotePlanetPlayerSetPlanetTagEvent extends RemotePlanetPlayerEvent {
    private final @Nullable String tag;
    private final @NotNull String targetServer;

    public RemotePlanetPlayerSetPlanetTagEvent(@NotNull UUID planetId,
                                               @NotNull UUID playerId,
                                               @Nullable String tag,
                                               @NotNull String targetServer) {
        super(planetId, playerId);
        this.tag = tag;
        this.targetServer = targetServer;
    }
}
