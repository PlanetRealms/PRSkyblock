package gg.mylittleplanet.skyblock.planet.leaderboard.hologram;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.leaderboard.PlanetLeaderboardEntry;
import gg.mylittleplanet.toolkit.data.DataManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.ComponentUtils;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PlanetLeaderboardHologramLinesManager extends DataManager<String> {

    public PlanetLeaderboardHologramLinesManager() {
        this.refresh();
    }

    public void refresh() {
        final List<String> temporary = new ArrayList<>();

        for (String text : PlanetGlobalConfig.Leaderboard.HOLOGRAM_HEADER.getValue())
            temporary.add(getFormattedText(text));

        final List<PlanetLeaderboardEntry> entries = MLPSkyblock.INSTANCE.getPlanetLeaderboardManager().getSet();

        for (int i = 1; i <= 10; i++) {
            if (entries.size() <= i - 1) {
                temporary.add(getFormattedText(PlanetGlobalConfig.Leaderboard.HOLOGRAM_NO_ENTRY.getValue().replace("<place>", i + "")));
                continue;
            }

            final PlanetLeaderboardEntry entry = entries.get(i - 1);
            temporary.add(getLeaderboardEntry(entry, i));
        }

        this.set(temporary);
    }

    public static @NotNull String getLeaderboardEntry(@NotNull PlanetLeaderboardEntry entry, int place) {
        return getFormattedText(PlanetGlobalConfig.Leaderboard.HOLOGRAM_ENTRY.getValue()
                .replace("<place>", place + "")
                .replace("<entry>", entry.owner())
                .replace("<points>", entry.planetPoints() + ""));
    }

    private static @NotNull String getFormattedText(@NotNull String text) {
        return ComponentUtils.toColoredLegacy(ColorUtils.color(text));
    }
}
