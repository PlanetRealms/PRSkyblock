package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.planet.remote.ForwardRemotePlanetCreateManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetCreateEvent.class)
public class RemotePlanetCreateListener implements EventSubscriber<RemotePlanetCreateEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();
    private final ForwardRemotePlanetCreateManager forwardRemotePlanetCreateManager = INSTANCE.getForwardRemotePlanetCreateManager();

    @Override
    public void onEvent(@NotNull RemotePlanetCreateEvent event) {
        final RemotePlanetData data = event.getPlanetData();
        this.leaderboardManager.addEntry(LeaderboardType.PLANET_TOTAL_POINTS, LeaderboardEntry.forPlanetPoints(data));
        for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
            final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);
            if (skillType == null) continue;

            this.leaderboardManager.addEntry(leaderboardType, LeaderboardEntry.forPlanetPoints(data, skillType));
        }

        this.remotePlanetManager.add(event.getInstanceId(), data);
        this.forwardRemotePlanetCreateManager.onRemotePlanetCreate(data);
    }
}