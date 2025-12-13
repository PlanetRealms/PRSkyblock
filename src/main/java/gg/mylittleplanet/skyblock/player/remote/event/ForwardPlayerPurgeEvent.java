package gg.mylittleplanet.skyblock.player.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * FIXME this event is unused?
 *   probably forgot to finish it. There's also an issue that purge is not removing member planet id from player data
 *   and I think that this event was supposed to help with that.
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlayerPurgeEvent extends RemoteEvent {
    private final @NotNull UUID playerId;
}
