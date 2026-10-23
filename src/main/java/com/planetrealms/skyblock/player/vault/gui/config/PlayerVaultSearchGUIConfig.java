package com.planetrealms.skyblock.player.vault.gui.config;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class PlayerVaultSearchGUIConfig extends GUIConfig {
    private final List<String> entryLore;

    public PlayerVaultSearchGUIConfig(String title,
                                      String[] pattern,
                                      Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                                      Map<String, GUIButton> items,
                                      List<String> entryLore) {
        super(title, pattern, buttonMappings, items);
        this.entryLore = entryLore;
    }
}
