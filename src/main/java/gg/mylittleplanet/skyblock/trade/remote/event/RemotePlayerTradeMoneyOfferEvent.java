package gg.mylittleplanet.skyblock.trade.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when the money offer is modified from a remote server.
 * This event is used to notify the remote server that the money offer was modified from a remote server in a trade.
 */
@Getter
public class RemotePlayerTradeMoneyOfferEvent extends RemotePlayerTradeEvent {
    private final @NotNull UUID playerId;
    private final long moneyOffer;

    public RemotePlayerTradeMoneyOfferEvent(@NotNull UUID tradeId,
                                            @NotNull UUID playerId,
                                            long moneyOffer) {
        super(tradeId);
        this.playerId = playerId;
        this.moneyOffer = moneyOffer;
    }
}
