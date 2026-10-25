package com.planetrealms.skyblock.leaderboard.config;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public record LeaderboardHologramConfig(
        @NotNull List<String> lines,
        @NotNull String entry,
        @NotNull String noEntry,
        @NotNull String personalEntry,
        @NotNull String personalUnranked,
        double lineSpacing,
        double clickWidth
) {
    private static final Pattern RANK_PLACEHOLDER = Pattern.compile("<(?:top|name|value)_([1-9][0-9]{0,2})>");

    public int getMaxRank() {
        int maxRank = 0;
        for (String line : this.lines) {
            final Matcher matcher = RANK_PLACEHOLDER.matcher(line);
            while (matcher.find())
                maxRank = Math.max(maxRank, Math.min(Integer.parseInt(matcher.group(1)), 100));
        }
        return maxRank;
    }
}
