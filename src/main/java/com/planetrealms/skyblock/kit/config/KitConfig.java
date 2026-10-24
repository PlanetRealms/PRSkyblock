package com.planetrealms.skyblock.kit.config;

import com.planetrealms.skyblock.requirement.ActionRequirement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

@NotNullByDefault
@AllArgsConstructor
@Getter
@Setter
public final class KitConfig {
    private final String id;
    private final long cooldownMillis;
    private ItemStack[] items;
    private final List<ActionRequirement> requirements;
    private final List<String> actions;
}
