package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This forwards a planet creation with the RPC feature.
 * Expects a {@link RemotePlanetLoadEvent} as a response.
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlanetCreateEvent extends RemoteEvent {
    private final @NotNull UUID playerId;
    private final @NotNull String template;
}