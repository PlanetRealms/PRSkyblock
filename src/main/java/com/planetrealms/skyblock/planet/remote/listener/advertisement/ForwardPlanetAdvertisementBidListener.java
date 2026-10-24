package com.planetrealms.skyblock.planet.remote.listener.advertisement;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.advertisement.ForwardPlanetAdvertisementBidEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetAdvertisementBidEvent.class)
public class ForwardPlanetAdvertisementBidListener implements PlanetEventSubscriber<ForwardPlanetAdvertisementBidEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetAdvertisementBidEvent event) {
        this.bidManager.placeBid(event.getPlanetId(), event.getBidIncrement());
    }
}
