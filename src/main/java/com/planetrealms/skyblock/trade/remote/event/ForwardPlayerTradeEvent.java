package com.planetrealms.skyblock.trade.remote.event;

import com.planetrealms.skyblock.player.remote.event.ForwardPlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class ForwardPlayerTradeEvent<T> extends ForwardPlayerEvent<T> {
    private final @NotNull UUID tradeId;

    public ForwardPlayerTradeEvent(@NotNull UUID playerId, @NotNull UUID tradeId) {
        super(playerId);
        this.tradeId = tradeId;
    }
}
