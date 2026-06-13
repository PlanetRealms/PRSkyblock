package com.planetrealms.skyblock.auction_house.remote.event;

import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote item is added for the AuctionHouse.
 * This event is used to notify the remote server about the creation of a new AH listing.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAuctionListingAddEvent extends RemoteEvent {
    private final @NotNull AuctionHouseItem item;
}
