package gg.mylittleplanet.skyblock.auction_house.remote.event;

import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote setDisplayItem expires for the AuctionHouse.
 * This event is used to notify the remote server about the expiration of an AH listing.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAuctionListingExpireEvent extends RemoteEvent {
    private final @NotNull AuctionHouseItem item;
}
