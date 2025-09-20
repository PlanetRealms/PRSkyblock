package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.commons.mongo.type.LocationData;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import org.jetbrains.annotations.NotNull;

public record LeaderboardHologramData(@NotNull LocationData locationData,
                                      @NotNull LeaderboardType leaderboardType) {
}
