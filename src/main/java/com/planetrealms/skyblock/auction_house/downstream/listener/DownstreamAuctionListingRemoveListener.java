package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.auction.DownstreamAuctionListingRemoveEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamAuctionListingRemoveEvent.class)
public class DownstreamAuctionListingRemoveListener implements ProtocolEventSubscriber<DownstreamAuctionListingRemoveEvent> {
    @Override
    public void onEventInternal(@NotNull DownstreamAuctionListingRemoveEvent event) {
        INSTANCE.getAuctionHouseManager().removeFromCache(event.getAuctionId());
    }
}
