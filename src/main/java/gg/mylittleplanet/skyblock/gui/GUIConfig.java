package gg.mylittleplanet.skyblock.gui;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record GUIConfig(
        @NotNull String title,
        @NotNull String @NotNull[] pattern,
        @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
        @NotNull Map<@NotNull String, @NotNull GUIButton> items
) {

    public record GUIButton(
            int slot,
            @NotNull ConfigItemBuilder itemBuilder) {

    }
}
