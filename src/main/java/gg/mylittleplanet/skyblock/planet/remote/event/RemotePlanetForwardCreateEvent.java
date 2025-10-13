package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class RemotePlanetForwardCreateEvent extends RemoteEvent {

    private final @NotNull UUID playerId;
    private final @NotNull String template;
}
