package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlanetCreateEvent.class)
public class RemotePlanetCreateListener implements EventSubscriber<RemotePlanetCreateEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetCreateEvent event) {
        System.out.println("REMOTE PLANET CREATE LISTENER: " + event.getInstanceId() + " - " + event.getPlanetData().getPlanetId());
        remotePlanetManager.add(event.getInstanceId(), event.getPlanetData());
    }
}