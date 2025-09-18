package gg.mylittleplanet.skyblock.kit.config;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public record KitConfig(
        @NotNull String displayName,
        @NotNull String @NotNull[] pattern,
        @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
        long cooldownMillis,
        @NotNull ConfigItemBuilder icon,
        @NotNull List<@NotNull ItemStack> items,
        @NotNull List<@NotNull ActionRequirement> requirements,
        @NotNull List<@NotNull String> actions
) {
}
