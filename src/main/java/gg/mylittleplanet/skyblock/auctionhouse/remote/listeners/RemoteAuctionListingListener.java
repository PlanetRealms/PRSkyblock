package gg.mylittleplanet.skyblock.auctionhouse.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.auctionhouse.remote.events.RemoteAuctionListingEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteAuctionListingEvent.class)
public class RemoteAuctionListingListener implements EventSubscriber<RemoteAuctionListingEvent> {

    @Override
    public void onEvent(@NotNull RemoteAuctionListingEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getAuctionHouseManager().addToCache(event.getItem());
    }
}
