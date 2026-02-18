package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class RemotePlayerTradeEvent extends RemotePlayerEvent {
    private final @NotNull UUID tradeId;

    public RemotePlayerTradeEvent(@NotNull UUID playerId, @NotNull UUID tradeId) {
        super(playerId);
        this.tradeId = tradeId;
    }
}
