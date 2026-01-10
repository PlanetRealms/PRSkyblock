package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.protocol.location.LocationData;
import org.jetbrains.annotations.NotNull;

public record LeaderboardHologramData(@NotNull LocationData locationData,
                                      @NotNull String leaderboardType) {
}
