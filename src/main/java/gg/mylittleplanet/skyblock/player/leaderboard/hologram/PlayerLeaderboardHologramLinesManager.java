package gg.mylittleplanet.skyblock.player.leaderboard.hologram;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.config.PlayerConfig;
import gg.mylittleplanet.skyblock.player.leaderboard.PlayerLeaderboardEntry;
import gg.mylittleplanet.toolkit.data.DataMapManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.ComponentUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlayerLeaderboardHologramLinesManager extends DataMapManager<MLPEconomyType, List<String>> {

    public PlayerLeaderboardHologramLinesManager() {
        this.refresh();
    }

    public void refresh() {
        final Map<MLPEconomyType, List<String>> lines = new HashMap<>();
        for (MLPEconomyType economyType : MLPEconomyType.values()) {
            final List<String> temporary = new ArrayList<>();

            for (String text : PlayerConfig.Leaderboard.HOLOGRAM_HEADER.getValue())
                temporary.add(getFormattedText(text));

            final List<PlayerLeaderboardEntry> entries = MLPSkyblock.INSTANCE.getPlayerLeaderboardManager().getLeaderboard(economyType);

            for (int i = 1; i <= 10; i++) {
                if (entries.size() <= i - 1) {
                    temporary.add(getFormattedText(PlayerConfig.Leaderboard.HOLOGRAM_NO_ENTRY.getValue().replace("<place>", i + "")));
                    continue;
                }

                final PlayerLeaderboardEntry entry = entries.get(i - 1);
                temporary.add(getLeaderboardEntry(entry, i));
            }

            lines.put(economyType, temporary);
        }

        this.set(lines);
    }

    public static @NotNull String getLeaderboardEntry(@NotNull PlayerLeaderboardEntry entry, int place) {
        return getFormattedText(PlayerConfig.Leaderboard.HOLOGRAM_ENTRY.getValue()
                .replace("<place>", place + "")
                .replace("<entry>", entry.playerName())
                .replace("<points>", entry.amount() + ""));
    }

    private static @NotNull String getFormattedText(@NotNull String text) {
        return ComponentUtils.toColoredLegacy(ColorUtils.color(text));
    }
}
