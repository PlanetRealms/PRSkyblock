package com.planetrealms.skyblock.trade.remote.communication;

import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.remote.communication.SkyblockForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * Backend request issued when a remote player accepts a trade request.
 * The receiver must confirm handling so the remote server about a player accepting a request.
 */
@Getter
@RequiredArgsConstructor
public class TradeInviteAcceptRequest extends SkyblockForwardRequest<Boolean> {
    private final @NotNull Trade trade;

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
