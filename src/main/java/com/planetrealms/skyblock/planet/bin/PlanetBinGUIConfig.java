package com.planetrealms.skyblock.planet.bin;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class PlanetBinGUIConfig extends GUIConfig {

    private final String[] itemPattern;
    private final List<String> itemLore;

    public PlanetBinGUIConfig(String title,
                              String[] pattern,
                              Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                              Map<String, GUIButton> items,
                              String[] itemPattern,
                              List<String> itemLore) {
        super(title, pattern, buttonMappings, items);
        this.itemPattern = itemPattern;
        this.itemLore = itemLore;
    }
}
