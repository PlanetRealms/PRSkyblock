package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

@Getter
@RequiredArgsConstructor
public enum LeaderboardHologramType {
    PLANET(Arrays.asList(LeaderboardType.getPlanetTypes())),
    PLAYER_MONEY(List.of(LeaderboardType.PLAYER_MONEY)),
    PLAYER_PLAYTIME(List.of(LeaderboardType.PLAYER_PLAYTIME));

    private final @NotNull List<@NotNull LeaderboardType> pages;

    public static @Nullable LeaderboardHologramType fromName(@NotNull String name) {
        for (LeaderboardHologramType type : values()) {
            if (type.name().equalsIgnoreCase(name))
                return type;
        }
        return null;
    }

    public static @NotNull LeaderboardHologramType forLeaderboard(@NotNull LeaderboardType leaderboardType) {
        return switch (leaderboardType) {
            case PLAYER_MONEY -> PLAYER_MONEY;
            case PLAYER_PLAYTIME -> PLAYER_PLAYTIME;
            default -> PLANET;
        };
    }
}
