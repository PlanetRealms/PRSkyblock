package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingAddEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemoteAuctionListingAddEvent.class)
public class RemoteAuctionListingAddListener implements SkyblockRemoteEventSubscriber<RemoteAuctionListingAddEvent> {

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingAddEvent event) {
        MLPSkyblock.INSTANCE.getAuctionHouseManager().addToCache(event.getItem());
    }
}
