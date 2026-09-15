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
    private final Map<String, List<String>> lines = new HashMap<>();

    public @NotNull List<@NotNull String> getLines(@NotNull String leaderboardType) {
        return this.lines.getOrDefault(leaderboardType, new ArrayList<>());
    }

    public void init(@NotNull String leaderboardType) {
        final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardType);
        if (leaderboard == null) return;

        final List<String> temporary = new ArrayList<>();

        for (Component text : leaderboard.getHologramHeader())
            temporary.add(ComponentUtils.toColoredLegacy(text));

        final List<LeaderboardEntry> entries = leaderboard.getEntries();

        for (int i = 1; i <= 10; i++) {
            if (entries.size() <= i - 1) {
                temporary.add(leaderboard.getNoHologramEntry(i));
                continue;
            }

            final LeaderboardEntry entry = entries.get(i - 1);
            temporary.add(leaderboard.getHologramEntry(entry, i));
        }

        this.lines.put(leaderboardType, temporary);
    }

    public void refresh() {
        final Map<String, List<String>> lines = new HashMap<>();
        for (AbstractLeaderboard leaderboard : INSTANCE.getLeaderboardManager().getLeaderboards()) {
            final List<String> temporary = new ArrayList<>();

            for (Component text : leaderboard.getHologramHeader())
                temporary.add(ComponentUtils.toColoredLegacy(text));

            final List<LeaderboardEntry> entries = leaderboard.getEntries();

            for (int i = 1; i <= 10; i++) {
                if (entries.size() <= i - 1) {
                    temporary.add(leaderboard.getNoHologramEntry(i));
                    continue;
                }

                final LeaderboardEntry entry = entries.get(i - 1);
                temporary.add(leaderboard.getHologramEntry(entry, i));
            }

            lines.put(leaderboard.getLeaderboardName(), temporary);
        }

        this.lines.clear();
        this.lines.putAll(lines);
    }
}
