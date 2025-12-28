package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadResponseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetLoadResponseEvent.class)
public class ForwardPlanetLoadResponseListener implements PlanetEventSubscriber<ForwardPlanetLoadResponseEvent> {
    private final ForwardPlanetManager forwardPlanetManager = INSTANCE.getForwardPlanetManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetLoadResponseEvent event) {
        final RemotePlanetData planetData = event.getPlanetData();
        this.forwardPlanetManager.onRemotePlanetLoad(event.getPlanetId(), planetData);
    }
}