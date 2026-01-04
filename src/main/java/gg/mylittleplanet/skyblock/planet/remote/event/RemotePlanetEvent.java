package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Base class for events related to remote planets.
 * This class is used to represent events that occur on a remote planet.
 */
@RequiredArgsConstructor
@Getter
public abstract class RemotePlanetEvent extends RemoteEvent {
    private final @NotNull UUID planetId;

    public RemotePlanetEvent(@NotNull String originServerId, @NotNull UUID planetId) {
        super(originServerId);
        this.planetId = planetId;
    }
}
