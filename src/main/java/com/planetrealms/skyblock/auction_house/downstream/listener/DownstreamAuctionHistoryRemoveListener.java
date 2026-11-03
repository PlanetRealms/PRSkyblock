package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.auction.DownstreamAuctionHistoryRemoveEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamAuctionHistoryRemoveEvent.class)
public class DownstreamAuctionHistoryRemoveListener implements ProtocolEventSubscriber<DownstreamAuctionHistoryRemoveEvent> {
    @Override
    public void onEventInternal(@NotNull DownstreamAuctionHistoryRemoveEvent event) {
        INSTANCE.getAuctionHistoryManager().removeFromCache(event.getAuctionId());
    }
}
