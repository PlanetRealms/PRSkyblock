package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementBidEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetAdvertisementBidEvent.class)
public class RemotePlanetAdvertisementBidListener implements PlanetEventSubscriber<RemotePlanetAdvertisementBidEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetAdvertisementBidEvent event) {
        this.bidManager.placeBid(event.getPlanetId(), event.getBidIncrement());
    }
}
