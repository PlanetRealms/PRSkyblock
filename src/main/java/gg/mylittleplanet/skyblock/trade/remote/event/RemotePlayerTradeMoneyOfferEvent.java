package gg.mylittleplanet.skyblock.trade.remote.event;

import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when the money offer is modified from a remote server.
 * This event is used to notify the remote server that the money offer was modified from a remote server in a trade.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlayerTradeMoneyOfferEvent extends RemoteEvent {
    private final @NotNull UUID targetId;
    private final long moneyOffer;
}
