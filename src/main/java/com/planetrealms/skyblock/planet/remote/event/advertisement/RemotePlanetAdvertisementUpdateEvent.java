package com.planetrealms.skyblock.planet.remote.event.advertisement;

import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementEntry;
import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public class RemotePlanetAdvertisementUpdateEvent extends RemoteEvent {
    private final long nextEndTimestamp;
    private final @NotNull List<@NotNull PlanetAdvertisementEntry> entries;
}
