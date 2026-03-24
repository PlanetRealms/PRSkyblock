package gg.mylittleplanet.skyblock.player.vault.gui.config;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@Getter
public class PlayerVaultSearchGUIConfig extends GUIConfig {
    private final @NotNull List<@NotNull String> entryLore;

    public PlayerVaultSearchGUIConfig(@NotNull String title,
                                      @NotNull String @NotNull[] pattern,
                                      @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                      @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                      @NotNull List<@NotNull String> entryLore) {
        super(title, pattern, buttonMappings, items);
        this.entryLore = entryLore;
    }
}
