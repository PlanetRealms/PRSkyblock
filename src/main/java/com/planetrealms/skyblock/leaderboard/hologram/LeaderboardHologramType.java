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

        // Existing hologram locations used the individual planet ranking names.
        for (LeaderboardType page : PLANET.getPages()) {
            if (page.name().equalsIgnoreCase(name))
                return PLANET;
        }

        return null;
    }
}
