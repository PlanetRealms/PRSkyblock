package gg.mylittleplanet.skyblock.shop.config;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public record ShopConfig(
        @NotNull String title,
        @NotNull String @NotNull[] pattern,
        @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
        @NotNull List<@NotNull ShopItem> items
) {

    public record ShopItem(
            int slot,
            @NotNull ConfigItemBuilder itemBuilder,
            @NotNull List<@NotNull ActionRequirement> requirements,
            @NotNull List<@NotNull String> actions
    ) {

    }
}
