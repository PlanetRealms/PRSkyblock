package com.planetrealms.skyblock.leaderboard.hologram;

import com.planetrealms.commons.utils.ComponentUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardType);
        if (leaderboard == null) return;

        final Map<String, CachedLines> updated = new HashMap<>(this.lines);
        updated.put(leaderboardType, this.buildLines(leaderboard));
        this.lines = Map.copyOf(updated);
    }

    public void refresh() {
        final Map<String, CachedLines> updated = new HashMap<>();
        for (AbstractLeaderboard leaderboard : INSTANCE.getLeaderboardManager().getLeaderboards())
            updated.put(leaderboard.getLeaderboardName(), this.buildLines(leaderboard));

        this.lines = Map.copyOf(updated);
    }

    private @NotNull CachedLines buildLines(@NotNull AbstractLeaderboard leaderboard) {
        final List<String> header = new ArrayList<>();
        for (Component component : leaderboard.getHologramHeader())
            header.add(ComponentUtils.toColoredLegacy(component));

        final int entryCount = LeaderboardHologramLayout.forLeaderboard(leaderboard.getLeaderboardName()).entryCount();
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
