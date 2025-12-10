package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.commons.utils.ComponentUtils;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LeaderboardHologramLinesManager extends DataMapManager<String, List<String>> {

    /**
     * Refresh all hologram lines.
     */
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

        this.set(lines);
    }
}
