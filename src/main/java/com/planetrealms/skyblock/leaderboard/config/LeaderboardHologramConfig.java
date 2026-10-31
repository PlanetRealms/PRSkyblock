package com.planetrealms.skyblock.leaderboard.config;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@NotNullByDefault
public record LeaderboardHologramConfig(
        String id,
        List<String> pages,
        @Nullable Map<String, String> pageNames,
        List<String> lines,
        String entry,
        String noEntry,
        String personalEntry,
        String personalUnranked,
        double lineSpacing,
        double clickWidth
) {
    private static final Pattern RANK_PLACEHOLDER = Pattern.compile("<(?:top|name|value)_([1-9][0-9]{0,2})>");

    public int getMaxRank() {
        int maxRank = 0;
        for (String line : this.lines) {
            final Matcher matcher = RANK_PLACEHOLDER.matcher(line);
            while (matcher.find())
                maxRank = Math.clamp(Integer.parseInt(matcher.group(1)), maxRank, 100);
        }
        return maxRank;
    }
}
