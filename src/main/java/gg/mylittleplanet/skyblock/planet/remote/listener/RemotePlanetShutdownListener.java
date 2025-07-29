package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlanetShutdownEvent.class)
public class RemotePlanetShutdownListener implements EventSubscriber<RemotePlanetShutdownEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetShutdownEvent event) {
        final String instanceId = event.getInstanceId();

        // update our local cache of remote planets
        remotePlanetManager.removeByPlanetId(instanceId, event.getPlanetData().getPlanetId());
    }
}