package gg.mylittleplanet.skyblock.trade.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when an item is removed from a remote server.
 * This event is used to notify the remote server that an item was removed from a remote server in a trade.
 */
@Getter
public class RemotePlayerTradeItemRemoveEvent extends RemotePlayerTradeEvent {
    private final @NotNull UUID playerId;
    private final @NotNull UUID itemId;

    public RemotePlayerTradeItemRemoveEvent(@NotNull UUID tradeId,
                                            @NotNull UUID playerId,
                                            @NotNull UUID itemId) {
        super(tradeId);
        this.playerId = playerId;
        this.itemId = itemId;
    }
}
