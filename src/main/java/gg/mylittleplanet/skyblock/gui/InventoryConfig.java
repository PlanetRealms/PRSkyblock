package gg.mylittleplanet.skyblock.gui;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record InventoryConfig(
        @NotNull String title,
        @NotNull String @NotNull[] pattern,
        @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
        @NotNull Map<@NotNull String, @NotNull InventoryItem> items
) {

    public record InventoryItem(
            int slot,
            @NotNull ConfigItemBuilder itemBuilder) {

    }
}
