package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.protocol.location.LocationData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record LeaderboardHologramData(@NotNull UUID id,
                                      @NotNull LocationData locationData,
                                      @NotNull String leaderboardType) {

    public LeaderboardHologramData(@NotNull LocationData locationData, @NotNull String leaderboardType) {
        this(UUID.randomUUID(), locationData, leaderboardType);
    }
}
