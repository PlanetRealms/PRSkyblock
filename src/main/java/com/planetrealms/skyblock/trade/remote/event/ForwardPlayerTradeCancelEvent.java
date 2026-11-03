package com.planetrealms.skyblock.trade.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Event triggered when a player cancels the trade.
 * Requests cancellation of the remote participant's trade and release of their offered items.
 */
@Getter
public class ForwardPlayerTradeCancelEvent extends ForwardPlayerTradeEvent<Boolean> {

    public ForwardPlayerTradeCancelEvent(@NotNull UUID playerId, @NotNull UUID tradeId) {
        super(playerId, tradeId);
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
