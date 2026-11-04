package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementManager;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidData;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementUpdateEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlanetAdvertisementUpdateEvent.class)
public class RemotePlanetAdvertisementUpdateHandler implements NotificationHandler<RemotePlanetAdvertisementUpdateEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();
    private final PlanetAdvertisementManager advertisementManager = INSTANCE.getPlanetAdvertisementManager();

    @Override
    public void handle(@NotNull RemotePlanetAdvertisementUpdateEvent event) {
        this.bidManager.set(new PlanetAdvertisementBidData(event.getNextEndTimestamp()));
        this.advertisementManager.replace(event.getEntries());
    }
}
