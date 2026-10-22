package com.planetrealms.skyblock.gui;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RequiredArgsConstructor
@Getter
@NotNullByDefault
public class GUIConfig {
    private final String title;
    private final String[] pattern;
    private final Map<Character, ButtonMapping> buttonMappings;
    private final Map<String, GUIButton> items;

    public record ButtonMapping(
            ConfigItemBuilder itemBuilder,
            List<String> actions
    ) {
    }

    public record GUIButton(
            Set<Integer> slots,
            ConfigItemBuilder itemBuilder
    ) {
    }
}
