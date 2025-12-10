package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is used to forward a planet purge to the server that holds the data.
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlanetPurgeEvent extends RemoteEvent {
    private final @NotNull UUID planetId;
}
