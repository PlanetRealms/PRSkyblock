package gg.mylittleplanet.skyblock.planet.leaderboard;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record PlanetLeaderboardEntry(@NotNull UUID planetId,
                                     @NotNull String owner,
                                     int planetPoints) implements Comparable<PlanetLeaderboardEntry> {

    public static @NotNull PlanetLeaderboardEntry from(@NotNull PlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        String owner = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(planetId);
        if (owner == null) owner = "N/A";

        return new PlanetLeaderboardEntry(planetId, owner, points.getTotalPoints());
    }

    public static @NotNull PlanetLeaderboardEntry from(@NotNull RemotePlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        String owner = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(planetId);
        if (owner == null) owner = "N/A";

        return new PlanetLeaderboardEntry(planetId, owner, points.getTotalPoints());
    }

    @Override
    public int compareTo(@NotNull PlanetLeaderboardEntry o) {
        return Integer.compare(this.planetPoints, o.planetPoints);
    }
}
