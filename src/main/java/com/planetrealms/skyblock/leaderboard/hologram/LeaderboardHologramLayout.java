package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The physical hologram layout is compiled once at creation/reload.
 * Each rendered line still evaluates its text for the individual viewer.
 */
public record LeaderboardHologramLayout(
        @NotNull List<@NotNull String> lines,
        int entryCount,
        double lineSpacing,
        double clickWidth,
        @Nullable String personalEntry,
        @NotNull String personalUnranked
) {
    public static @NotNull LeaderboardHologramLayout forType(@Nullable LeaderboardHologramType type) {
        final List<String> lines;
        final Integer count;
        final Double spacing;
        final Double clickWidth;
        final String personalEntry;
        final String personalUnranked;

        if (type == LeaderboardHologramType.PLANET) {
            lines = LeaderboardConfig.Planet.HOLOGRAM_LAYOUT.get();
            count = LeaderboardConfig.Planet.HOLOGRAM_ENTRIES_COUNT.get();
            spacing = LeaderboardConfig.Planet.HOLOGRAM_LINE_SPACING.get();
            clickWidth = LeaderboardConfig.Planet.HOLOGRAM_CLICK_WIDTH.get();
            personalEntry = LeaderboardConfig.Planet.HOLOGRAM_PERSONAL_ENTRY.get();
            personalUnranked = LeaderboardConfig.Planet.HOLOGRAM_PERSONAL_UNRANKED.get();
        } else if (type == LeaderboardHologramType.PLAYER_MONEY) {
            lines = LeaderboardConfig.Player.HOLOGRAM_LAYOUT.get();
            count = LeaderboardConfig.Player.HOLOGRAM_ENTRIES_COUNT.get();
            spacing = LeaderboardConfig.Player.HOLOGRAM_LINE_SPACING.get();
            clickWidth = null;
            personalEntry = LeaderboardConfig.Player.HOLOGRAM_PERSONAL_ENTRY.get();
            personalUnranked = LeaderboardConfig.Player.HOLOGRAM_PERSONAL_UNRANKED.get();
        } else if (type == LeaderboardHologramType.PLAYER_PLAYTIME) {
            lines = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_LAYOUT.get();
            count = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_ENTRIES_COUNT.get();
            spacing = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_LINE_SPACING.get();
            clickWidth = null;
            personalEntry = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_PERSONAL_ENTRY.get();
            personalUnranked = LeaderboardConfig.PlayerPlaytime.HOLOGRAM_PERSONAL_UNRANKED.get();
        } else {
            lines = LeaderboardConfig.Custom.HOLOGRAM_LAYOUT.get();
            count = LeaderboardConfig.Custom.HOLOGRAM_ENTRIES_COUNT.get();
            spacing = LeaderboardConfig.Custom.HOLOGRAM_LINE_SPACING.get();
            clickWidth = null;
            personalEntry = LeaderboardConfig.Custom.HOLOGRAM_PERSONAL_ENTRY.get();
            personalUnranked = LeaderboardConfig.Custom.HOLOGRAM_PERSONAL_UNRANKED.get();
        }

        final List<String> defaultLayout = type == LeaderboardHologramType.PLANET
                ? List.of("<page-title>", "<click-hint>", "<header>", "<entries>", "<personal>")
                : List.of("<header>", "<entries>", "<personal>");

        return new LeaderboardHologramLayout(
                lines == null || lines.isEmpty() ? defaultLayout : List.copyOf(lines),
                count == null ? 10 : Math.max(0, Math.min(100, count)),
                spacing == null ? 0.25 : Math.max(0.05, Math.min(2.0, spacing)),
                clickWidth == null ? 3.0 : Math.max(0.5, Math.min(16.0, clickWidth)),
                personalEntry,
                personalUnranked == null ? "" : personalUnranked
        );
    }

    public static @NotNull LeaderboardHologramLayout forLeaderboard(@NotNull String name) {
        return forType(LeaderboardHologramType.fromName(name));
    }
}
