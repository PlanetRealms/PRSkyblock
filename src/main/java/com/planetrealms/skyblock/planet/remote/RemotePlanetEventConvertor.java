package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.event.planet.UpstreamPlanetLoadEvent;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardManager;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetCreateEvent;
import com.planetrealms.skyblock.planet.event.PlanetLoadEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static org.bukkit.event.EventPriority.MONITOR;

/**
 * Converts local planet events to remote planet events.
 * This is used to notify other servers about planet creation, loading, shutdown, etc.
 */
@PRListener
public class RemotePlanetEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetCreate(PlanetCreateEvent event) {
        final RemotePlanetData data = RemotePlanetData.of(event.getPlanetInstance());

        final AbstractLeaderboard totalPoints = this.leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS);
        if (totalPoints != null) {
            totalPoints.addEntry(PlanetLeaderboardEntry.forPlanetPoints(data));
        }

        for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
            final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);
            if (skillType == null) continue;

            final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardType);
            if (leaderboard != null) {
                leaderboard.addEntry(PlanetLeaderboardEntry.forPlanetPoints(data, skillType));
            }
        }

        remoteEventBus.post(new RemotePlanetCreateEvent(data));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        final RemotePlanetData data = RemotePlanetData.of(instance);

        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlanetLoadEvent(instance.getPlanetId(), data.toProtocolData()));
        remoteEventBus.post(new RemotePlanetLoadEvent(data));
    }
}
