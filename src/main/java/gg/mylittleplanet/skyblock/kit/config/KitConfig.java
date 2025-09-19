package gg.mylittleplanet.skyblock.kit.config;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
public final class KitConfig {
    private final @NotNull String displayName;
    private final long cooldownMillis;
    private final @NotNull ConfigItemBuilder icon;
    private @Nullable ItemStack @NotNull [] items;
    private final @NotNull List<@NotNull ActionRequirement> requirements;
    private final @NotNull List<@NotNull String> actions;
    private final @NotNull GUIConfig guiConfig;
}
