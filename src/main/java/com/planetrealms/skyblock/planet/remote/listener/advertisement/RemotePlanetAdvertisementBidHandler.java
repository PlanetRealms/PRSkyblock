package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementBidEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlanetAdvertisementBidEvent.class)
public final class RemotePlanetAdvertisementBidHandler
        implements NotificationHandler<RemotePlanetAdvertisementBidEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void handle(RemotePlanetAdvertisementBidEvent notification) {
        this.bidManager.placeBid(
                notification.getPlanetId(),
                notification.getBidIncrement()
        );
    }
}
