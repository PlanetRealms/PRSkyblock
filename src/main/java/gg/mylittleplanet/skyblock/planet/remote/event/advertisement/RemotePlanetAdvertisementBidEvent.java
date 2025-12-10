package gg.mylittleplanet.skyblock.planet.remote.event.advertisement;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called from a remote server, when a planet bids and
 * it needs to be updated on all servers.
 */
@RequiredArgsConstructor
@Getter
public class RemotePlanetAdvertisementBidEvent extends RemoteEvent {
    private final @NotNull UUID planetId;
    private final long bidIncrement;

}