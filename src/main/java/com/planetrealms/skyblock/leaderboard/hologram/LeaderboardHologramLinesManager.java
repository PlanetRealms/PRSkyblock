package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramLinesManager {
    private volatile Map<String, List<TopEntry>> entries = Map.of();

    public @Nullable TopEntry getEntry(@NotNull String leaderboardType, int place) {
        final List<TopEntry> top = this.entries.get(leaderboardType);
        return top == null || place < 1 || place > top.size() ? null : top.get(place - 1);
    }

    public void refresh() {
        final Map<String, Integer> ranks = new HashMap<>();
        for (LeaderboardHologramType type : LeaderboardHologramType.values()) {
            final var config = LeaderboardConfig.getHologram(type);
            for (String page : config.pages())
                ranks.merge(page, config.getMaxRank(), Math::max);
        }

        final Map<String, List<TopEntry>> updated = new HashMap<>();
        for (Map.Entry<String, Integer> rank : ranks.entrySet()) {
            final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(rank.getKey());
            if (leaderboard == null) continue;

            updated.put(rank.getKey(), leaderboard.getTopEntries(rank.getValue()).stream()
                    .map(entry -> new TopEntry(
                            INSTANCE.getPlayerManager().getPlayerNameByIdSafe(entry.getUniqueId()),
                            getValue(rank.getKey(), entry)
                    ))
                    .toList());
        }

        this.entries = Map.copyOf(updated);
    }

    public static @NotNull String getValue(@NotNull String leaderboardName, @NotNull LeaderboardEntry entry) {
        return leaderboardName.equals("PLAYER_PLAYTIME")
                ? TimeUtils.formatTime((long) entry.getValue() / 1000L)
                : String.valueOf((int) entry.getValue());
    }

    public record TopEntry(@NotNull String name, @NotNull String value) {
    }
}
