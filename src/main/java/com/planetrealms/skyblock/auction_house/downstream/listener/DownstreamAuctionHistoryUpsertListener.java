package com.planetrealms.skyblock.auction_house.downstream.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.auction.DownstreamAuctionHistoryUpsertEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamAuctionHistoryUpsertEvent.class)
public class DownstreamAuctionHistoryUpsertListener implements ProtocolEventSubscriber<DownstreamAuctionHistoryUpsertEvent> {
    @Override
    public void onEventInternal(@NotNull DownstreamAuctionHistoryUpsertEvent event) {
        INSTANCE.getAuctionHistoryManager().upsert(event.getItem());
    }
}
