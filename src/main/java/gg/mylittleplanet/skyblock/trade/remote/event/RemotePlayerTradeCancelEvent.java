package gg.mylittleplanet.skyblock.trade.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player cancels the trade.
 * This event is used to notify the remote server.
 */
@Getter
public class RemotePlayerTradeCancelEvent extends RemotePlayerTradeEvent {

    public RemotePlayerTradeCancelEvent(@NotNull UUID playerId, @NotNull UUID tradeId) {
        super(playerId, tradeId);
    }
}
