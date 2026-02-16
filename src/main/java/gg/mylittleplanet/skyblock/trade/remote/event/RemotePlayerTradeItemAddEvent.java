package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when an item is added from a remote server.
 * This event is used to notify the remote server that an item was added from a remote server in a trade.
 */
@Getter
public class RemotePlayerTradeItemAddEvent extends RemotePlayerTradeEvent {
    private final @NotNull UUID playerId;
    private final @NotNull RemoteItemStack itemStack;

    public RemotePlayerTradeItemAddEvent(@NotNull UUID tradeId,
                                         @NotNull UUID playerId,
                                         @NotNull RemoteItemStack itemStack) {
        super(tradeId);
        this.playerId = playerId;
        this.itemStack = itemStack;
    }
}
