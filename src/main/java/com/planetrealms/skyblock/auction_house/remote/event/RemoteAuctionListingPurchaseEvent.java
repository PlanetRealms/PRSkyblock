package com.planetrealms.skyblock.auction_house.remote.event;

import com.planetrealms.skyblock.auction_house.history.AuctionHistoryItem;
import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote item is purchased from the AuctionHouse.
 * This event is used to notify the remote server about the purchase of an item.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAuctionListingPurchaseEvent extends RemoteEvent {
    private final @NotNull AuctionHistoryItem item;
}
