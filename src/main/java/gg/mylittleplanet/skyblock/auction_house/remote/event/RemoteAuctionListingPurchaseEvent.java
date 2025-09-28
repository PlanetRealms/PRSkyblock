package gg.mylittleplanet.skyblock.auction_house.remote.event;

import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote setDisplayItem is purchased from the AuctionHouse.
 * This event is used to notify the remote server about the purchase of an setDisplayItem.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAuctionListingPurchaseEvent extends RemoteEvent {
    private final @NotNull AuctionHistoryItem item;
}
