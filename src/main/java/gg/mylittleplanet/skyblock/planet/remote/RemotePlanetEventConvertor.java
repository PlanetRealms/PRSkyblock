package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.event.PlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static org.bukkit.event.EventPriority.*;

/**
 * Converts local planet events to remote planet events.
 * This is used to notify other servers about planet creation, loading, shutdown, etc.
 */
@MLPListener
public class RemotePlanetEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
    private final LeaderboardManager leaderboardManager = MLPSkyblock.INSTANCE.getLeaderboardManager();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetCreate(PlanetCreateEvent event) {
        final RemotePlanetData data = RemotePlanetData.of(event.getPlanetInstance());

        this.leaderboardManager.addEntry(LeaderboardType.PLANET_TOTAL_POINTS, LeaderboardEntry.forPlanetPoints(data));
        for (LeaderboardType leaderboardType : LeaderboardType.getPlanetTypes()) {
            final SkillType skillType = SkillType.fromLeaderboardType(leaderboardType);
            if (skillType == null) continue;

            this.leaderboardManager.addEntry(leaderboardType, LeaderboardEntry.forPlanetPoints(data, skillType));
        }

        remoteEventBus.post(new RemotePlanetCreateEvent(data));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        remoteEventBus.post(new RemotePlanetLoadEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetShutdown(PlanetShutdownEvent event) {
        remoteEventBus.post(new RemotePlanetShutdownEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }
}
