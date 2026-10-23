package com.planetrealms.skyblock.leaderboard.gui.config;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;

@Getter
@NotNullByDefault
public class PlanetLeaderboardGUIConfig extends LeaderboardGUIConfig {
    private final String memberEntry;

    public PlanetLeaderboardGUIConfig(String title,
                                      String[] pattern,
                                      Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                                      Map<String, GUIButton> items,
                                      int ownEntrySlot,
                                      int maxLeaderboardEntries,
                                      Map<Integer, String> entryColors,
                                      String memberEntry) {
        super(title, pattern, buttonMappings, items, ownEntrySlot, maxLeaderboardEntries, entryColors);
        this.memberEntry = memberEntry;
    }
}
