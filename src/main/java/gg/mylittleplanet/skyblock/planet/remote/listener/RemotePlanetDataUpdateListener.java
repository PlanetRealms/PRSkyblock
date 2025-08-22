package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.leaderboard.PlanetLeaderboardManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPRemoteListener(eventType = RemotePlanetDataUpdateEvent.class)
public class RemotePlanetDataUpdateListener implements EventSubscriber<RemotePlanetDataUpdateEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();
    private final PlanetLeaderboardManager planetLeaderboardManager = MLPSkyblock.INSTANCE.getPlanetLeaderboardManager();

    @Override
    public void onEvent(@NotNull RemotePlanetDataUpdateEvent event) {
        final String instanceId = event.getInstanceId();
        final UUID planetId = event.getPlanetId();

        final RemotePlanetData data = event.getPlanetData();
        final RemotePlanetData current = this.remotePlanetManager.getPlanetDataByPlanetId(planetId);
        if (current != null && data.getPoints().getTotalPoints() != current.getPoints().getTotalPoints())
            this.planetLeaderboardManager.modifyEntry(data);

        // update the remote planet data with the new changes
        remotePlanetManager.add(instanceId, event.getPlanetData());
        // this is done so if this server uses the planet data but the planet is not loaded here it will force
        // it to re-fetch the data from the database where it's now saved with the new changes
        planetDataManager.removeFromCache(planetId);
    }
}