package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.communication.advertisement.PlanetAdvertisementBidNotification;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetAdvertisementBidNotification.class)
public final class PlanetAdvertisementBidNotificationHandler
        implements NotificationHandler<PlanetAdvertisementBidNotification> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void handle(PlanetAdvertisementBidNotification notification) {
        this.bidManager.placeBid(
                notification.getPlanetId(),
                notification.getBidIncrement()
        );
    }
}
