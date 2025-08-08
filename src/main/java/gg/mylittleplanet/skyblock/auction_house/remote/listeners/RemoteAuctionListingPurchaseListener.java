package gg.mylittleplanet.skyblock.auction_house.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.remote.events.RemoteAuctionListingPurchaseEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteAuctionListingPurchaseEvent.class)
public class RemoteAuctionListingPurchaseListener implements EventSubscriber<RemoteAuctionListingPurchaseEvent> {

    @Override
    public void onEvent(@NotNull RemoteAuctionListingPurchaseEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getAuctionHouseManager().removeFromCache(event.getItem().getAuctionId());
    }
}
