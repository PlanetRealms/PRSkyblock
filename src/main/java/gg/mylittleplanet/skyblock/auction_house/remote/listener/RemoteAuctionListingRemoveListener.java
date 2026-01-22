package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingRemoveEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemoteAuctionListingRemoveEvent.class)
public class RemoteAuctionListingRemoveListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingRemoveEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingRemoveEvent event) {
        final AuctionHouseItem item = event.getItem();
        MLPSkyblock.INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
    }
}
