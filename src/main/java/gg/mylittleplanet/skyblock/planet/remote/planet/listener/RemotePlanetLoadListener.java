package gg.mylittleplanet.skyblock.planet.remote.planet.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.RemotePlanetLoadEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlanetLoadEvent.class)
public class RemotePlanetLoadListener implements EventSubscriber<RemotePlanetLoadEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetLoadEvent event) {
        remotePlanetManager.add(event.getInstanceId(), event.getPlanetData());
    }
}