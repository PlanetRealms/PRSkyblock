package com.planetrealms.skyblock.auction_house.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.auction_house.history.AuctionHistoryItem;
import com.planetrealms.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;

import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteAuctionListingPurchaseEvent.class)
public class RemoteAuctionListingPurchaseListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingPurchaseEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingPurchaseEvent event) {
        final AuctionHistoryItem item = event.getItem();
        INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
        INSTANCE.getAuctionHistoryManager().addToCache(item);
    }
}
