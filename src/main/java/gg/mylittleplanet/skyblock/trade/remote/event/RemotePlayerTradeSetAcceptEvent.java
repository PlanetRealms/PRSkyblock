package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player accepts the trade.
 * This event is used to notify the remote server.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeSetAcceptEvent extends RemoteEvent {
    private final @NotNull UUID tradeId;
    private final @NotNull UUID playerId;
    private final boolean accepted;
}
