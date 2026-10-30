package com.planetrealms.skyblock.leaderboard.hologram;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum LeaderboardHologramType {
    PLANET,
    PLAYER_MONEY,
    PLAYER_PLAYTIME;

    public static @Nullable LeaderboardHologramType fromName(@NotNull String name) {
        for (LeaderboardHologramType type : values()) {
            if (type.name().equalsIgnoreCase(name))
                return type;
        }
        return null;
    }
}
