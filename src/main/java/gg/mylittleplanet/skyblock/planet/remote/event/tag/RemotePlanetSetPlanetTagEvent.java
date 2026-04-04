package gg.mylittleplanet.skyblock.planet.remote.event.tag;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Fired when a planet tag changes on a remote planet.
 */
@Getter
// FIXME create RPC and use it!
public class RemotePlanetSetPlanetTagEvent extends RemotePlanetEvent {
    private final @Nullable String tag;
    private final @NotNull String targetServer;

    public RemotePlanetSetPlanetTagEvent(@NotNull UUID planetId,
                                         @Nullable String tag,
                                         @NotNull String targetServer) {
        super(planetId);
        this.tag = tag;
        this.targetServer = targetServer;
    }
}
