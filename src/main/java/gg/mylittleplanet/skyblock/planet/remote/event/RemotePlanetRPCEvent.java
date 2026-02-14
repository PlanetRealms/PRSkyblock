package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.toolkit.message_queue.RemoteRPCEvent;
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
public abstract class RemotePlanetRPCEvent<T> extends RemoteRPCEvent<T> {
    private final @NotNull UUID planetId;

    public RemotePlanetRPCEvent(@NotNull String originServerId, @NotNull UUID planetId) {
        super(originServerId);
        this.planetId = planetId;
    }
}
