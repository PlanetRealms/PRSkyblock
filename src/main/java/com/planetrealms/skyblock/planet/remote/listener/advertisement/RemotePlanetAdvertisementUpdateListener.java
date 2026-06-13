package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.advertisement.PlanetAdvertisementManager;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidData;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementUpdateEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetAdvertisementUpdateEvent.class)
public class RemotePlanetAdvertisementUpdateListener implements PlanetEventSubscriber<RemotePlanetAdvertisementUpdateEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();
    private final PlanetAdvertisementManager advertisementManager = INSTANCE.getPlanetAdvertisementManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetAdvertisementUpdateEvent event) {
        this.bidManager.set(new PlanetAdvertisementBidData(event.getNextEndTimestamp()));
        this.advertisementManager.replace(event.getEntries());
    }
}
