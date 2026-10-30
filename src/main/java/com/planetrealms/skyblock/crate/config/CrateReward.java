package com.planetrealms.skyblock.crate.config;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
@Getter
@AllArgsConstructor
public class CrateReward {
    private final String id;
    private final double weight;
    private final double occurrenceWeight;
    private final boolean guaranteed;
    private final boolean uniqueUntilComplete;
    private final ConfigItemBuilder previewItem;

    @Setter
    private @Nullable ItemStack[] items;
}
