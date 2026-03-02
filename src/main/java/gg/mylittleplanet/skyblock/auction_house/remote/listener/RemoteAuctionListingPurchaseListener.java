package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;

import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteAuctionListingPurchaseEvent.class)
public class RemoteAuctionListingPurchaseListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingPurchaseEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingPurchaseEvent event) {
        final AuctionHistoryItem item = event.getItem();
        INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
        INSTANCE.getAuctionHistoryManager().addToCache(item);
    }
}
