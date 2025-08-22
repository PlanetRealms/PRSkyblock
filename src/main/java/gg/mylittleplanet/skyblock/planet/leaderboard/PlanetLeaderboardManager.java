package gg.mylittleplanet.skyblock.planet.leaderboard;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.toolkit.data.DataManager;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class PlanetLeaderboardManager extends DataManager<PlanetLeaderboardEntry> {

    public void loadAction() {
        final List<PlanetData> sorted = MLPSkyblock.INSTANCE.getPlanetDataManager().getPlanetLeaderboard();
        this.addAll(sorted.stream().map(PlanetLeaderboardEntry::from).toList());
    }

    public void modifyEntry(@NotNull RemotePlanetData data) {
        this.getSet().removeIf(entry -> entry.planetId().equals(data.getPlanetId()));

        final PlanetLeaderboardEntry newEntry = PlanetLeaderboardEntry.from(data);
        int index = Collections.binarySearch(this.getSet(), newEntry, Comparator.reverseOrder());
        if (index < 0)
            index = -(index + 1); // Calculate insertion point


        this.getSet().add(index, newEntry);
    }

    public int getIndex(@NotNull PlanetLeaderboardEntry entry) {
        return Collections.binarySearch(this.getSet(), entry, Comparator.reverseOrder());
    }
}
