package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@RequiredArgsConstructor
@Getter
public abstract class RemotePlayerTradeEvent extends RemoteEvent {
    private final @NotNull UUID tradeId;
}
