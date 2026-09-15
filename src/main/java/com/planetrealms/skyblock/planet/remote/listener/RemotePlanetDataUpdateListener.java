package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetDataUpdateEvent.class)
public class RemotePlanetDataUpdateListener implements PlanetEventSubscriber<RemotePlanetDataUpdateEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetDataUpdateEvent event) {
        final String instanceId = event.getOriginServerId();
        final UUID planetId = event.getPlanetId();

        final RemotePlanetData data = event.getPlanetData();
        final RemotePlanetData current = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (current != null) {
            final double previousPoints = current.getPoints().getTotalPoints();
            final double newPoints = data.getPoints().getTotalPoints();
            if (newPoints != previousPoints) {
                final AbstractLeaderboard totalPoints = this.leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS);
                if (totalPoints != null) {
                    totalPoints.modifyEntry(
                            PlanetLeaderboardEntry.forPlanetPoints(current),
                            newPoints
                    );
                }

                for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
                    final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);
                    if (skillType == null) continue;

                    final double previousSkillPoints = current.getPoints().getSource(skillType.getSourceType()).getTotalPoints();
                    final double newSkillPoints = data.getPoints().getSource(skillType.getSourceType()).getTotalPoints();
                    if (previousSkillPoints == newSkillPoints) continue;

                    final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardType);
                    if (leaderboard != null) {
                        leaderboard.modifyEntry(
                                PlanetLeaderboardEntry.forPlanetPoints(current, skillType),
                                newSkillPoints
                        );
                    }
                }
            }
        }

        // update the remote planet data with the new changes
        remotePlanetManager.add(instanceId, event.getPlanetData());
        // this is done so if this server uses the planet data but the planet is not loaded here it will force
        // it to re-fetch the data from the database where it's now saved with the new changes
        planetDataManager.removeFromCache(planetId);
    }
}
