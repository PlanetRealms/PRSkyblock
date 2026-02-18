package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote player accepts a trade request.
 * This event is used to notify the remote server about a player accepting a request.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeRequestAcceptEvent extends RemoteEvent {
    private final @NotNull Trade trade;
}
