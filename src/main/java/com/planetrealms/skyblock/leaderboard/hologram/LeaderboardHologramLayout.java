package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record LeaderboardHologramLayout(
        @NotNull List<@NotNull String> lines,
        int entryCount,
        double lineSpacing,
        double clickWidth,
        @NotNull String personalEntry,
        @NotNull String personalUnranked
) {
    public static @NotNull LeaderboardHologramLayout forType(@NotNull LeaderboardHologramType type) {
        return switch (type) {
            case PLANET -> create(
                    LeaderboardConfig.Planet.HOLOGRAM_LAYOUT.get(),
                    LeaderboardConfig.Planet.HOLOGRAM_ENTRIES_COUNT.get(),
                    LeaderboardConfig.Planet.HOLOGRAM_LINE_SPACING.get(),
                    LeaderboardConfig.Planet.HOLOGRAM_CLICK_WIDTH.get(),
                    LeaderboardConfig.Planet.HOLOGRAM_PERSONAL_ENTRY.get(),
                    LeaderboardConfig.Planet.HOLOGRAM_PERSONAL_UNRANKED.get()
            );
            case PLAYER_MONEY -> create(
                    LeaderboardConfig.Player.HOLOGRAM_LAYOUT.get(),
                    LeaderboardConfig.Player.HOLOGRAM_ENTRIES_COUNT.get(),
                    LeaderboardConfig.Player.HOLOGRAM_LINE_SPACING.get(),
                    0.0,
                    LeaderboardConfig.Player.HOLOGRAM_PERSONAL_ENTRY.get(),
                    LeaderboardConfig.Player.HOLOGRAM_PERSONAL_UNRANKED.get()
            );
            case PLAYER_PLAYTIME -> create(
                    LeaderboardConfig.PlayerPlaytime.HOLOGRAM_LAYOUT.get(),
                    LeaderboardConfig.PlayerPlaytime.HOLOGRAM_ENTRIES_COUNT.get(),
                    LeaderboardConfig.PlayerPlaytime.HOLOGRAM_LINE_SPACING.get(),
                    0.0,
                    LeaderboardConfig.PlayerPlaytime.HOLOGRAM_PERSONAL_ENTRY.get(),
                    LeaderboardConfig.PlayerPlaytime.HOLOGRAM_PERSONAL_UNRANKED.get()
            );
        };
    }

    public static @NotNull LeaderboardHologramLayout forLeaderboard(@NotNull LeaderboardType type) {
        return forType(LeaderboardHologramType.forLeaderboard(type));
    }

    private static @NotNull LeaderboardHologramLayout create(
            @NotNull List<String> lines,
            int entryCount,
            double lineSpacing,
            double clickWidth,
            @NotNull String personalEntry,
            @NotNull String personalUnranked
    ) {
        return new LeaderboardHologramLayout(
                List.copyOf(lines),
                Math.max(0, Math.min(100, entryCount)),
                Math.max(0.05, Math.min(2.0, lineSpacing)),
                Math.max(0.0, Math.min(16.0, clickWidth)),
                personalEntry,
                personalUnranked
        );
    }
}
