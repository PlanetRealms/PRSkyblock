package com.planetrealms.skyblock.trade.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player cancels the trade.
 * Requests cancellation of the remote participant's trade and release of their offered items.
 */
@Getter
public class ForwardPlayerTradeCancelEvent extends ForwardPlayerTradeEvent {

    public ForwardPlayerTradeCancelEvent(@NotNull UUID playerId, @NotNull UUID tradeId) {
        super(playerId, tradeId);
    }
}
