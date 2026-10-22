package com.planetrealms.skyblock.gui;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public class GUIConfig {
    private final @NotNull String title;
    private final @NotNull String @NotNull[] pattern;
    private final @NotNull Map<@NotNull Character, @NotNull ButtonMapping> buttonMappings;
    private final @NotNull Map<@NotNull String, @NotNull GUIButton> items;

    public record ButtonMapping(
            @NotNull ConfigItemBuilder itemBuilder,
            @NotNull List<@NotNull String> actions) {
    }

    public record GUIButton(
            @NotNull Set<@NotNull Integer> slots,
            @NotNull ConfigItemBuilder itemBuilder) {
    }
}
