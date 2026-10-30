package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class CrateGUIConfig extends GUIConfig {
    private final List<Integer> reelColumns;
    private final List<Integer> reelRows;

    public CrateGUIConfig(String title, String[] pattern,
                          Map<Character, ButtonMapping> buttonMappings,
                          Map<String, GUIButton> items,
                          List<Integer> reelColumns, List<Integer> reelRows) {
        super(title, pattern, buttonMappings, items);
        this.reelColumns = reelColumns;
        this.reelRows = reelRows;
    }
}
