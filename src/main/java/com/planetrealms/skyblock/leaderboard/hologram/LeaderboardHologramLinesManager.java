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
    private volatile Map<String, List<String>> lines = Map.of();

    public @NotNull List<@NotNull String> getLines(@NotNull String leaderboardType) {
        return this.lines.getOrDefault(leaderboardType, List.of());
    }

    public void refresh(@NotNull String leaderboardType) {
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardType);
        if (leaderboard == null) return;

        final Map<String, List<String>> updated = new HashMap<>(this.lines);
        updated.put(leaderboardType, this.buildLines(leaderboard));
        this.lines = Map.copyOf(updated);
    }

    public void refresh() {
        final Map<String, List<String>> updated = new HashMap<>();
        for (AbstractLeaderboard leaderboard : INSTANCE.getLeaderboardManager().getLeaderboards())
            updated.put(leaderboard.getLeaderboardName(), this.buildLines(leaderboard));

        this.lines = Map.copyOf(updated);
    }

    private @NotNull List<@NotNull String> buildLines(@NotNull AbstractLeaderboard leaderboard) {
        final List<String> result = new ArrayList<>();

        for (Component header : leaderboard.getHologramHeader())
            result.add(ComponentUtils.toColoredLegacy(header));

        final List<LeaderboardEntry> entries = leaderboard.getTopEntries(10);
        for (int place = 1; place <= 10; place++) {
            result.add(entries.size() >= place
                    ? leaderboard.getHologramEntry(entries.get(place - 1), place)
                    : leaderboard.getNoHologramEntry(place));
        }

        return List.copyOf(result);
    }
}
