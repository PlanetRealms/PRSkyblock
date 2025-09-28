package gg.mylittleplanet.skyblock.auction_house.remote.event;

import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Event triggered when a remote setDisplayItem is removed manually from the auction house.
 * This event is used to notify the remote server about the removal of an AH listing.
 */
@Getter
@RequiredArgsConstructor
public class RemoteAuctionListingRemoveEvent extends RemoteEvent {
    private final @NotNull AuctionHouseItem item;
}
