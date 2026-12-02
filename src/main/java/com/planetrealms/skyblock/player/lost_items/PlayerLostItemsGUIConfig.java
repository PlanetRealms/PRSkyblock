package com.planetrealms.skyblock.player.lost_items;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class PlayerLostItemsGUIConfig extends GUIConfig {
    private final List<String> itemLore;

    public PlayerLostItemsGUIConfig(String title,
                                    String[] pattern,
                                    Map<Character, ButtonMapping> buttonMappings,
                                    Map<String, GUIButton> items,
                                    List<String> itemLore) {
        super(title, pattern, buttonMappings, items);
        this.itemLore = itemLore;
    }
}
