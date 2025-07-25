package gg.mylittleplanet.skyblock.planet;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemoteServerUpdateOnlinePlanetsDBEvent;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * This listener is responsible for syncing the planets from the local server to the remote server
 * when the remote server starts. It sends all online planets to the remote server so that it can
 * update its database with the current state of the planets.
 */
@MLPRemoteListener(eventType = RemoteServerStartEvent.class)
public class PlanetDBSyncListener implements EventSubscriber<RemoteServerStartEvent> {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    // this is done because if the remote server starts after this local server has already
    // been running it won't know about the players which were not yet saved to the database
    // but are currently online on this server
    @Override
    public void onEvent(@NotNull RemoteServerStartEvent event) {
        final Set<RemotePlanetData> planetDataSet = planetManager.getValues().stream()
                .map(RemotePlanetData::of)
                .collect(Collectors.toUnmodifiableSet());
        System.out.println("Sending all online planets to remote server: " + event.getInstanceId());
        remoteEventBus.postToServer(new RemoteServerUpdateOnlinePlanetsDBEvent(planetDataSet), event.getInstanceId());
    }

    @MLPRemoteListener(eventType = RemoteServerUpdateOnlinePlanetsDBEvent.class)
    public static class UpdateAllPlayerDBEventListener implements EventSubscriber<RemoteServerUpdateOnlinePlanetsDBEvent> {
        private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();

        @Override
        public void onEvent(@NotNull RemoteServerUpdateOnlinePlanetsDBEvent event) {
            System.out.println("UPDATE ALL PLANETS DB EVENT RECEIVED");
            final Set<RemotePlanetData> planetDataSet = event.getRemotePlanetDataSet();
            remotePlanetManager.add(event.getInstanceId(), planetDataSet);
        }
    }
}
