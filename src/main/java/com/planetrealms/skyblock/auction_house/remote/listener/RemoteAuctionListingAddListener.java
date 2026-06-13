package com.planetrealms.skyblock.auction_house.remote.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.auction_house.remote.event.RemoteAuctionListingAddEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@PRRemoteListener(RemoteAuctionListingAddEvent.class)
public class RemoteAuctionListingAddListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingAddEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingAddEvent event) {
        PRSkyblock.INSTANCE.getAuctionHouseManager().addToCache(event.getItem());
    }
}
