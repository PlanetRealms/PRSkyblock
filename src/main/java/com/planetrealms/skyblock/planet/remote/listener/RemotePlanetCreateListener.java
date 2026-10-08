package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetCreateEvent.class)
public class RemotePlanetCreateListener implements PlanetEventSubscriber<RemotePlanetCreateEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();


    @Override
    public void onEventInternal(@NotNull RemotePlanetCreateEvent event) {
        final RemotePlanetData data = event.getPlanetData();

        final AbstractLeaderboard totalPoints = this.leaderboardManager.getPlanetTotalPointsLeaderboard();
        totalPoints.upsertEntry(PlanetLeaderboardEntry.forPlanetPoints(data));

        for (PlanetSkillType skillType : PlanetSkillType.values()) {
            final AbstractLeaderboard leaderboard = this.leaderboardManager.getPlanetSkillLeaderboard(skillType);
            leaderboard.upsertEntry(PlanetLeaderboardEntry.forPlanetPoints(data, skillType));
        }

        this.remotePlanetManager.add(event.getOriginServerId(), data);

    }
}