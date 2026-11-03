package com.planetrealms.skyblock.trade.remote.event;

import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * Event triggered when a remote player accepts a trade request.
 * This event is used to notify the remote server about a player accepting a request.
 */
@Getter
@RequiredArgsConstructor
public class ForwardPlayerTradeRequestAcceptEvent extends ForwardEvent<Boolean> {
    private final @NotNull Trade trade;

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
