package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetPurgeEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPurgeEvent.class)
public class RemotePlanetPurgeListener implements PlanetEventSubscriber<RemotePlanetPurgeEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPurgeEvent event) {
        final var planetId = event.getPlanetId();
        this.remotePlanetManager.removePlanetEverywhere(planetId);
        this.planetDataManager.removeFromCache(planetId);
        this.planetDataManager.setCachedPlanetTag(planetId, null);

        final AbstractLeaderboard totalPoints = this.leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS.name());
        if (totalPoints != null)
            totalPoints.getEntries().removeIf(entry -> entry.getUniqueId().equals(planetId));

        for (LeaderboardType type : LeaderboardType.getPlanetTypes()) {
            final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(type.name());
            if (leaderboard != null)
                leaderboard.getEntries().removeIf(entry -> entry.getUniqueId().equals(planetId));
        }
        this.leaderboardManager.updateHolograms();
    }
}
