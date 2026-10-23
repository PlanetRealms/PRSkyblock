package com.planetrealms.skyblock.player.rank;

import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class RankGUIConfig extends GUIConfig {
    private final List<RankEntry> rankEntries;

    public RankGUIConfig(String title,
                         String[] pattern,
                         Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                         Map<String, GUIButton> items,
                         List<RankEntry> rankEntries) {
        super(title, pattern, buttonMappings, items);
        this.rankEntries = rankEntries;
        this.rankEntries.sort((r1, r2) -> Integer.compare(r2.priority, r1.priority));
    }

    public record RankEntry(
            String rankName,
            int priority,
            long starsCost,
            List<String> purchaseActions,
            ConfigItemBuilder available,
            ConfigItemBuilder discounted,
            ConfigItemBuilder bought,
            int slot
    ) {}
}
