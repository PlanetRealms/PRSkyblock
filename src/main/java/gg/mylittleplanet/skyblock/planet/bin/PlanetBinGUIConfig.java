package gg.mylittleplanet.skyblock.planet.bin;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

@Getter
public class PlanetBinGUIConfig extends GUIConfig {

    private final @NotNull String @NotNull[] itemPattern;
    private final @NotNull List<@NotNull String> itemLore;

    public PlanetBinGUIConfig(@NotNull String title,
                              @NotNull String @NotNull[] pattern,
                              @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                              @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                              @NotNull String @NotNull[] itemPattern,
                              @NotNull List<@NotNull String> itemLore) {
        super(title, pattern, buttonMappings, items);
        this.itemPattern = itemPattern;
        this.itemLore = itemLore;
    }
}
