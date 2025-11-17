package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetLoadResponseEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(ForwardPlanetLoadResponseEvent.class)
public class ForwardPlanetLoadResponseListener implements EventSubscriber<ForwardPlanetLoadResponseEvent> {
    private final ForwardPlanetManager forwardPlanetManager = INSTANCE.getForwardPlanetManager();

    @Override
    public void onEvent(@NotNull ForwardPlanetLoadResponseEvent event) {
        final RemotePlanetData planetData = event.getPlanetData();
        this.forwardPlanetManager.onRemotePlanetLoad(event.getPlanetId(), planetData);
    }
}