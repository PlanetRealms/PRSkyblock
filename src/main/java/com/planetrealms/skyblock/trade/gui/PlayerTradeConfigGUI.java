package com.planetrealms.skyblock.trade.gui;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;

@Getter
@NotNullByDefault
public class PlayerTradeConfigGUI extends GUIConfig {
    private final String[] leftPattern;
    private final String[] rightPattern;
    private final int maxTradeItems;

    public PlayerTradeConfigGUI(String title,
                                String[] pattern,
                                Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                                Map<String, GUIButton> items,
                                String[] leftPattern,
                                String[] rightPattern,
                                int maxTradeItems) {
        super(title, pattern, buttonMappings, items);
        this.leftPattern = leftPattern;
        this.rightPattern = rightPattern;
        this.maxTradeItems = maxTradeItems;
    }
}
