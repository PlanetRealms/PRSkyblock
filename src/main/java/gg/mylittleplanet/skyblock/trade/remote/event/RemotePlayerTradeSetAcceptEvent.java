package gg.mylittleplanet.skyblock.trade.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player accepts the trade.
 * This event is used to notify the remote server.
 */
@Getter
public class RemotePlayerTradeSetAcceptEvent extends RemotePlayerTradeEvent {
    private final boolean accepted;

    public RemotePlayerTradeSetAcceptEvent(@NotNull UUID playerId,
                                           @NotNull UUID tradeId,
                                           boolean accepted) {
        super(playerId, tradeId);
        this.accepted = accepted;
    }
}
