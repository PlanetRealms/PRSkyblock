package gg.mylittleplanet.skyblock.leaderboard.gui.config;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class LeaderboardGUIConfig extends GUIConfig {
    private final int ownEntrySlot;
    private final int maxLeaderboardEntries;
    private final @NotNull Map<@NotNull Integer, @NotNull String> entryColors;

    public LeaderboardGUIConfig(@NotNull String title,
                                @NotNull String @NotNull [] pattern,
                                @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                int ownEntrySlot,
                                int maxLeaderboardEntries,
                                @NotNull Map<@NotNull Integer, @NotNull String> entryColors) {
        super(title, pattern, buttonMappings, items);
        this.ownEntrySlot = ownEntrySlot;
        this.maxLeaderboardEntries = maxLeaderboardEntries;
        this.entryColors = entryColors;
    }
}
