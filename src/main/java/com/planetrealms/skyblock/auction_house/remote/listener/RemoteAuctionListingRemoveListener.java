package com.planetrealms.skyblock.auction_house.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.remote.event.RemoteAuctionListingRemoveEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@PRRemoteListener(RemoteAuctionListingRemoveEvent.class)
public class RemoteAuctionListingRemoveListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingRemoveEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingRemoveEvent event) {
        final AuctionHouseItem item = event.getItem();
        PRSkyblock.INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
    }
}
