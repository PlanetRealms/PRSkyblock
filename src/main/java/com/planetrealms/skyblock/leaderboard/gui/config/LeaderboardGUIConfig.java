package com.planetrealms.skyblock.leaderboard.gui.config;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;

@Getter
@NotNullByDefault
public class LeaderboardGUIConfig extends GUIConfig {
    private final int ownEntrySlot;
    private final int maxLeaderboardEntries;
    private final Map<Integer, String> entryColors;

    public LeaderboardGUIConfig(String title,
                                String[] pattern,
                                Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                                Map<String, GUIButton> items,
                                int ownEntrySlot,
                                int maxLeaderboardEntries,
                                Map<Integer, String> entryColors) {
        super(title, pattern, buttonMappings, items);
        this.ownEntrySlot = ownEntrySlot;
        this.maxLeaderboardEntries = maxLeaderboardEntries;
        this.entryColors = entryColors;
    }
}
