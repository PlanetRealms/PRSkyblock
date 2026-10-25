package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.ComponentUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LeaderboardHologramLinesManager {
    private volatile Map<String, CachedLines> lines = Map.of();

    public @NotNull List<String> getHeader(@NotNull String leaderboardType) {
        final CachedLines cached = this.lines.get(leaderboardType);
        return cached == null ? List.of() : cached.header();
    }

    public @NotNull String getRankLine(@NotNull String leaderboardType, int rankIndex) {
        final CachedLines cached = this.lines.get(leaderboardType);
        return cached == null || rankIndex >= cached.entries().size()
                ? "" : cached.entries().get(rankIndex);
    }

    public void refresh(@NotNull String leaderboardType) {
        for (LeaderboardType type : LeaderboardType.values()) {
            if (!type.name().equals(leaderboardType)) continue;

            final Map<String, CachedLines> updated = new HashMap<>(this.lines);
            updated.put(leaderboardType, this.buildLines(type));
            this.lines = Map.copyOf(updated);
            return;
        }
    }

    public void refresh() {
        final Map<String, CachedLines> updated = new HashMap<>();
        for (LeaderboardType type : LeaderboardType.values())
            updated.put(type.name(), this.buildLines(type));

        this.lines = Map.copyOf(updated);
    }

    private @NotNull CachedLines buildLines(@NotNull LeaderboardType type) {
        final AbstractLeaderboard leaderboard = type.getLeaderboard();
        final List<String> header = new ArrayList<>();
        for (Component component : leaderboard.getHologramHeader())
            header.add(ComponentUtils.toColoredLegacy(component));

        final int entryCount = LeaderboardHologramLayout.forLeaderboard(type).entryCount();
        final List<LeaderboardEntry> top = leaderboard.getTopEntries(entryCount);
        final List<String> entries = new ArrayList<>(entryCount);

        for (int place = 1; place <= entryCount; place++) {
            entries.add(top.size() >= place
                    ? leaderboard.getHologramEntry(top.get(place - 1), place)
                    : leaderboard.getNoHologramEntry(place));
        }

        return new CachedLines(List.copyOf(header), List.copyOf(entries));
    }

    private record CachedLines(@NotNull List<String> header, @NotNull List<String> entries) {
    }
}
