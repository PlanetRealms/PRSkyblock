package gg.mylittleplanet.skyblock.planet.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is called from a remote server when they request a planet creation.
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlanetCreateEvent extends RemoteEvent {
    private final @NotNull UUID playerId;
    private final @NotNull String template;
}
