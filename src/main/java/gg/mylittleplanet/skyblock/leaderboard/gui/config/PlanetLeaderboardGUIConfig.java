package gg.mylittleplanet.skyblock.leaderboard.gui.config;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlanetLeaderboardGUIConfig extends LeaderboardGUIConfig {
    private final @NotNull String memberEntry;

    public PlanetLeaderboardGUIConfig(@NotNull String title,
                                      @NotNull String @NotNull [] pattern,
                                      @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                      @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                      int ownEntrySlot,
                                      int maxLeaderboardEntries,
                                      @NotNull Map<@NotNull Integer, @NotNull String> entryColors,
                                      @NotNull String memberEntry) {
        super(title, pattern, buttonMappings, items, ownEntrySlot, maxLeaderboardEntries, entryColors);
        this.memberEntry = memberEntry;
    }
}
