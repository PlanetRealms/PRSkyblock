package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingRemoveEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteAuctionListingRemoveEvent.class)
public class RemoteAuctionListingRemoveListener implements EventSubscriber<RemoteAuctionListingRemoveEvent> {

    @Override
    public void onEvent(@NotNull RemoteAuctionListingRemoveEvent event) throws Throwable {
        final AuctionHouseItem item = event.getItem();
        MLPSkyblock.INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
    }
}
