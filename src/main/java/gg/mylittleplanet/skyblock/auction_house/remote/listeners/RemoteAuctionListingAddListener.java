package gg.mylittleplanet.skyblock.auction_house.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auction_house.remote.events.RemoteAuctionListingAddEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteAuctionListingAddEvent.class)
public class RemoteAuctionListingAddListener implements EventSubscriber<RemoteAuctionListingAddEvent> {

    @Override
    public void onEvent(@NotNull RemoteAuctionListingAddEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getAuctionHouseManager().addToCache(event.getItem());
    }
}
