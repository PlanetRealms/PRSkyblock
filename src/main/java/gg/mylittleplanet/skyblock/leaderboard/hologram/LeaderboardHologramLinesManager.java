package gg.mylittleplanet.skyblock.leaderboard.hologram;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.commons.utils.ComponentUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LeaderboardHologramLinesManager extends DataMapManager<LeaderboardType, List<String>> {

    public void refresh() {
        final Map<LeaderboardType, List<String>> lines = new HashMap<>();
        for (LeaderboardType type : LeaderboardType.values()) {
            final List<String> temporary = new ArrayList<>();

            for (Component text : type.getLeaderboard().getHologramHeader())
                temporary.add(ComponentUtils.toColoredLegacy(text));

            final AbstractLeaderboard leaderboard = type.getLeaderboard();
            final List<LeaderboardEntry> entries = MLPSkyblock.INSTANCE.getLeaderboardManager().getLeaderboard(type);

            for (int i = 1; i <= 10; i++) {
                if (entries.size() <= i - 1) {
                    temporary.add(leaderboard.getNoHologramEntry(i));
                    continue;
                }

                final LeaderboardEntry entry = entries.get(i - 1);
                temporary.add(leaderboard.getHologramEntry(entry, i));
            }

            lines.put(type, temporary);
        }

        this.set(lines);
    }
}
