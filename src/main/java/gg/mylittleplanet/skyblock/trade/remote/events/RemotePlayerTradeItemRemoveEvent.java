package gg.mylittleplanet.skyblock.trade.remote.events;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when an item is removed from a remote server.
 * This event is used to notify the remote server that an item was removed from a remote server in a trade.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeItemRemoveEvent extends RemoteEvent {
    private final @NotNull UUID targetId;
    private final @NotNull UUID itemId;
}
