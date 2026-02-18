package gg.mylittleplanet.skyblock.planet.remote.listener.advertisement;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementManager;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidData;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementUpdateEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetAdvertisementUpdateEvent.class)
public class RemotePlanetAdvertisementUpdateListener implements PlanetEventSubscriber<RemotePlanetAdvertisementUpdateEvent> {
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();
    private final PlanetAdvertisementManager advertisementManager = INSTANCE.getPlanetAdvertisementManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetAdvertisementUpdateEvent event) {
        this.bidManager.setAsync(new PlanetAdvertisementBidData(event.getNextEndTimestamp()));
        this.advertisementManager.replace(event.getEntries());
    }
}
