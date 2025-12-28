package gg.mylittleplanet.skyblock.planet.remote.listener.advertisement;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementBidEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetAdvertisementBidEvent.class)
public class RemotePlanetAdvertisementBidListener implements PlanetEventSubscriber<RemotePlanetAdvertisementBidEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetAdvertisementBidEvent event) {
        this.bidManager.placeBid(event.getPlanetId(), event.getBidIncrement());
    }
}
