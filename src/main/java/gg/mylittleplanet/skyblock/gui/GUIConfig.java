package gg.mylittleplanet.skyblock.gui;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
@Getter
public class GUIConfig {
    private final @NotNull String title;
    private final @NotNull String @NotNull[] pattern;
    private final @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings;
    private final @NotNull Map<@NotNull String, @NotNull GUIButton> items;

    public record GUIButton(
            @NotNull Set<@NotNull Integer> slots,
            @NotNull ConfigItemBuilder itemBuilder) {
    }
}
