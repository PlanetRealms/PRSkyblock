package com.planetrealms.skyblock.planet.remote.event.advertisement;

import com.planetrealms.toolkit.message_queue.RemoteEvent;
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