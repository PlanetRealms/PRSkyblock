package com.planetrealms.skyblock.trade.remote.event;

import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote player accepts a trade request.
 * This event is used to notify the remote server about a player accepting a request.
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlayerTradeRequestAcceptEvent extends RemoteEvent {
    private final @NotNull Trade trade;
}
