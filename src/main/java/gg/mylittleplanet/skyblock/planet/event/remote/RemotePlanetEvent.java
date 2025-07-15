package gg.mylittleplanet.skyblock.planet.event.remote;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public class RemotePlanetEvent implements RemoteEvent {
    private final @NotNull UUID planetId;
}
