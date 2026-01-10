package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.PlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.ProxyPlanetData;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.planet.ProxyPlanetLoadEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static org.bukkit.event.EventPriority.MONITOR;

/**
 * Converts local planet events to remote planet events.
 * This is used to notify other servers about planet creation, loading, shutdown, etc.
 */
@MLPListener
public class RemotePlanetEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final LeaderboardManager leaderboardManager = INSTANCE.getLeaderboardManager();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetCreate(PlanetCreateEvent event) {
        final RemotePlanetData data = RemotePlanetData.of(event.getPlanetInstance());

        final AbstractLeaderboard totalPoints = this.leaderboardManager.getLeaderboard(LeaderboardType.PLANET_TOTAL_POINTS.name());
        totalPoints.addEntry(PlanetLeaderboardEntry.forPlanetPoints(data));

        for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
            final PlanetSkillType skillType = PlanetSkillType.fromLeaderboardType(leaderboardType);
            if (skillType == null) continue;

            final AbstractLeaderboard leaderboard = this.leaderboardManager.getLeaderboard(leaderboardType.name());
            leaderboard.addEntry(PlanetLeaderboardEntry.forPlanetPoints(data, skillType));
        }

        remoteEventBus.post(new RemotePlanetCreateEvent(data));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        final RemotePlanetData data = RemotePlanetData.of(instance);

        INSTANCE.getProxyEventBus().post(new ProxyPlanetLoadEvent(instance.getPlanetId(), ProxyPlanetData.from(data)));
        remoteEventBus.post(new RemotePlanetLoadEvent(data));
    }
}
