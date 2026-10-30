package com.planetrealms.skyblock.crate.config;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
@Getter
@AllArgsConstructor
public class CrateReward {
    private final String id;
    private final double weight;
    private final double occurrenceWeight;
    // Reserved for the later shard/guaranteed-drop implementation.
    private final boolean guaranteed;
    // Reserved for rewards that must be collected once before duplicates are allowed.
    private final boolean uniqueUntilComplete;
    private final ConfigItemBuilder previewItem;

    @Setter
    private ItemStack[] items;
}
