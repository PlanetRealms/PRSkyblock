package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetDataUpdateEvent.class)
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
                final AbstractLeaderboard totalPoints = this.leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS.name());
                totalPoints.modifyEntry(
                        PlanetLeaderboardEntry.forPlanetPoints(current),
                        newPoints
                );

                for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
                    final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);
                    if (skillType == null) continue;

                    final double previousSkillPoints = current.getPoints().getSource(skillType.getSourceType()).getTotalPoints();
                    final double newSkillPoints = data.getPoints().getSource(skillType.getSourceType()).getTotalPoints();
                    if (previousSkillPoints == newSkillPoints) continue;

                    final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardType.name());
                    leaderboard.modifyEntry(
                            PlanetLeaderboardEntry.forPlanetPoints(current, skillType),
                            newSkillPoints
                    );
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