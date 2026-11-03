package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.auction.DownstreamAuctionListingUpsertEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamAuctionListingUpsertEvent.class)
public class DownstreamAuctionListingUpsertListener implements ProtocolEventSubscriber<DownstreamAuctionListingUpsertEvent> {
    @Override
    public void onEventInternal(@NotNull DownstreamAuctionListingUpsertEvent event) {
        INSTANCE.getAuctionHouseManager().upsert(event.getItem());
    }
}
