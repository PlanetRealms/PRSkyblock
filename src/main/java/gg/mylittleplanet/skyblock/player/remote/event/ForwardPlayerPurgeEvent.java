package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * FIXME this event is unused?
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlayerPurgeEvent extends RemoteEvent {
    private final @NotNull UUID playerId;
}
