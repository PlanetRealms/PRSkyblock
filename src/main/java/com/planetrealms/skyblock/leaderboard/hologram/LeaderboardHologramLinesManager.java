package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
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

    public void refresh(@NotNull String leaderboardType) {
        for (LeaderboardType type : LeaderboardType.values()) {
            if (!type.name().equals(leaderboardType)) continue;

            final Map<String, List<TopEntry>> updated = new HashMap<>(this.entries);
            updated.put(leaderboardType, this.buildEntries(type));
            this.entries = Map.copyOf(updated);
            return;
        }
    }

    public void refresh() {
        final Map<String, List<TopEntry>> updated = new HashMap<>();
        for (LeaderboardType type : LeaderboardType.values())
            updated.put(type.name(), this.buildEntries(type));

        this.entries = Map.copyOf(updated);
    }

    private @NotNull List<TopEntry> buildEntries(@NotNull LeaderboardType type) {
        final AbstractLeaderboard leaderboard = type.getLeaderboard();
        final int count = LeaderboardConfig.getHologram(LeaderboardHologramType.forLeaderboard(type)).getMaxRank();

        return leaderboard.getTopEntries(count).stream()
                .map(entry -> new TopEntry(
                        INSTANCE.getPlayerManager().getPlayerNameByIdSafe(entry.getUniqueId()),
                        getValue(type, entry)
                ))
                .toList();
    }

    public static @NotNull String getValue(@NotNull LeaderboardType type, @NotNull LeaderboardEntry entry) {
        return type == LeaderboardType.PLAYER_PLAYTIME
                ? TimeUtils.formatTime((long) entry.getValue() / 1000L)
                : String.valueOf((int) entry.getValue());
    }

    public record TopEntry(@NotNull String name, @NotNull String value) {
    }
}
