package gg.mylittleplanet.skyblock.planet.remote.event.advertisement;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public class RemotePlanetAdvertisementBidEvent extends RemoteEvent {
    private final @NotNull UUID planetId;
    private final long bidIncrement;

}