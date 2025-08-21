package gg.mylittleplanet.skyblock.planet.leaderboard;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.leaderboard.tasks.PlanetLeaderboardRefreshTask;
import gg.mylittleplanet.toolkit.data.DataManager;

import java.util.*;

public class PlanetLeaderboardManager extends DataManager<PlanetLeaderboardEntry> {

    public PlanetLeaderboardManager() {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(new PlanetLeaderboardRefreshTask());
    }

    /**
     * Should be called async.
     * This refreshes the leaderboard.
     */
    public void processLeaderboard() {
        this.clear();

        final Set<PlanetLeaderboardEntry> entries = new HashSet<>();
        for (PlanetData entry : MLPSkyblock.INSTANCE.getPlanetDataManager().getPlanetLeaderboard())
            entries.add(PlanetLeaderboardEntry.from(entry));

        this.addAll(entries);
    }
}
