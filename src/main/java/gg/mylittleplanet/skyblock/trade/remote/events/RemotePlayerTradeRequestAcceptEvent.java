package gg.mylittleplanet.skyblock.trade.remote.events;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a remote player accepts a trade request.
 * This event is used to notify the remote server about a player accepting a request.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeRequestAcceptEvent extends RemoteEvent {
    private final @NotNull UUID sourceId;
    private final @NotNull PlayerTradeInfo tradeInfo;
}
