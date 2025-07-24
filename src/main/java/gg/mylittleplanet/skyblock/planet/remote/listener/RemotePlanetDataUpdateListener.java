package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlanetDataUpdateEvent.class)
public class RemotePlanetDataUpdateListener implements EventSubscriber<RemotePlanetDataUpdateEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetDataUpdateEvent event) {
        final String instanceId = event.getInstanceId();
 
        remotePlanetManager.add(instanceId, event.getPlanetData());
    }
}