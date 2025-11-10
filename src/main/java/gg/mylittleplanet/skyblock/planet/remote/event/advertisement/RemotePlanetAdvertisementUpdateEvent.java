package gg.mylittleplanet.skyblock.planet.remote.event.advertisement;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementEntry;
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
