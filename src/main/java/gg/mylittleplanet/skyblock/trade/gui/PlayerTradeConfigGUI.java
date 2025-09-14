package gg.mylittleplanet.skyblock.trade.gui;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

@Getter
public class PlayerTradeConfigGUI extends GUIConfig {

    private final @NotNull String @NotNull[] leftPattern;
    private final @NotNull String @NotNull[] rightPattern;
    private final int maxTradeItems;

    public PlayerTradeConfigGUI(@NotNull String title,
                                @NotNull String @NotNull[] pattern,
                                @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                @NotNull String @NotNull[] leftPattern,
                                @NotNull String @NotNull[] rightPattern,
                                int maxTradeItems) {
        super(title, pattern, buttonMappings, items);
        this.leftPattern = leftPattern;
        this.rightPattern = rightPattern;
        this.maxTradeItems = maxTradeItems;
    }
}
