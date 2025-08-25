package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.jetbrains.annotations.NotNull;

public record LeaderboardHologramData(@NotNull LocationData locationData,
                                      @NotNull LeaderboardType leaderboardType) {
}
