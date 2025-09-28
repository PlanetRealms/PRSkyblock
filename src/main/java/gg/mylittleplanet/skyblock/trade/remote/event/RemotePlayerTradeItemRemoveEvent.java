package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when an setDisplayItem is removed from a remote server.
 * This event is used to notify the remote server that an setDisplayItem was removed from a remote server in a trade.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeItemRemoveEvent extends RemoteEvent {
    private final @NotNull UUID targetId;
    private final @NotNull UUID itemId;
}
