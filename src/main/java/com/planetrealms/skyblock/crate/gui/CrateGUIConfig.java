package com.planetrealms.skyblock.crate.gui;

import com.planetrealms.protocol.sound.PRSound;
import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;

@Getter
@NotNullByDefault
public class CrateGUIConfig extends GUIConfig {
    private final List<Integer> reelSlots;
    private final PRSound reelTickSound;

    public CrateGUIConfig(String title, String[] pattern,
                          Map<Character, ButtonMapping> buttonMappings,
                          Map<String, GUIButton> items,
                          List<Integer> reelSlots, PRSound reelTickSound) {
        super(title, pattern, buttonMappings, items);
        this.reelSlots = reelSlots;
        this.reelTickSound = reelTickSound;
    }
}
