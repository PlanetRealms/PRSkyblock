package com.planetrealms.skyblock.auction_house.remote.event;

import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

/**
 * Event triggered when a remote item expires for the AuctionHouse.
 * Requests the seller's hosting server to return the expired listing item.
 */
@Getter
@RequiredArgsConstructor
public class ForwardAuctionListingExpireEvent extends ForwardEvent<Boolean> {
    private final @NotNull AuctionHouseItem item;

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
