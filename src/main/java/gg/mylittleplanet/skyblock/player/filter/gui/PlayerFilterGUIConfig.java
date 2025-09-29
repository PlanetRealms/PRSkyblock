package gg.mylittleplanet.skyblock.player.filter.gui;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@Getter
public class PlayerFilterGUIConfig extends GUIConfig {

    private final @NotNull List<@NotNull String> entryLore;

    public PlayerFilterGUIConfig(@NotNull String title,
                                 @NotNull String @NotNull[] pattern,
                                 @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                 @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                 @NotNull List<@NotNull String> entryLore) {
        super(title, pattern, buttonMappings, items);
        this.entryLore = entryLore;
    }
}
