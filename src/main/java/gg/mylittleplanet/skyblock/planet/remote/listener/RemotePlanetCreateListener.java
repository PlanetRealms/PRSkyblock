package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetCreateManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetCreateEvent.class)
public class RemotePlanetCreateListener implements PlanetEventSubscriber<RemotePlanetCreateEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final ForwardPlanetCreateManager forwardPlanetCreateManager = INSTANCE.getForwardPlanetCreateManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetCreateEvent event) {
        final RemotePlanetData data = event.getPlanetData();

        final AbstractLeaderboard totalPoints = this.leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS.name());
        totalPoints.addEntry(PlanetLeaderboardEntry.forPlanetPoints(data));

        for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
            final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);
            if (skillType == null) continue;

            final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardType.name());
            leaderboard.addEntry(PlanetLeaderboardEntry.forPlanetPoints(data, skillType));
        }

        this.remotePlanetManager.add(event.getOriginServerId(), data);
        this.forwardPlanetCreateManager.onRemotePlanetCreate(data);
    }
}