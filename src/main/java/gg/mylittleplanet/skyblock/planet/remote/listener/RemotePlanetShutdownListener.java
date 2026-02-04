package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlanetShutdownEvent.class)
public class RemotePlanetShutdownListener implements PlanetEventSubscriber<RemotePlanetShutdownEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetShutdownEvent event) {
        final String instanceId = event.getOriginServerId();

        // update our local cache of remote planets
        remotePlanetManager.removeByPlanetId(instanceId, event.getPlanetData().getPlanetId());
    }
}