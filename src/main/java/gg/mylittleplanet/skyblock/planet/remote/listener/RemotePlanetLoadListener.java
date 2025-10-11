package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.ForwardRemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetLoadEvent.class)
public class RemotePlanetLoadListener implements EventSubscriber<RemotePlanetLoadEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final ForwardRemotePlanetManager forwardRemotePlanetManager = INSTANCE.getForwardRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetLoadEvent event) {
        final RemotePlanetData planetData = event.getPlanetData();

        System.out.println("Planet load event - deferring!");
        this.remotePlanetManager.add(event.getInstanceId(), planetData);
        this.forwardRemotePlanetManager.onRemotePlanetLoad(planetData);
    }
}