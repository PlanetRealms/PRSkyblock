package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.protocol.location.LocationData;
import org.jetbrains.annotations.NotNull;

public record LeaderboardHologramData(@NotNull String id,
                                      @NotNull LocationData locationData,
                                      @NotNull LeaderboardHologramType leaderboardType) {
}
