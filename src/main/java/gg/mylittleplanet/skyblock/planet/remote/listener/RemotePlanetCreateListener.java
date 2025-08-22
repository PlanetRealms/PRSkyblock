package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.leaderboard.PlanetLeaderboardManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlanetCreateEvent.class)
public class RemotePlanetCreateListener implements EventSubscriber<RemotePlanetCreateEvent> {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();
    private final PlanetLeaderboardManager planetLeaderboardManager = MLPSkyblock.INSTANCE.getPlanetLeaderboardManager();

    @Override
    public void onEvent(@NotNull RemotePlanetCreateEvent event) {
        this.remotePlanetManager.add(event.getInstanceId(), event.getPlanetData());
        this.planetLeaderboardManager.modifyEntry(event.getPlanetData());
    }
}