package com.planetrealms.skyblock.crate.config;

import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
@Getter
@AllArgsConstructor
public class CrateReward {
    private final String id;
    private final double weight;
    // Reserved for the later shard/guaranteed-drop implementation.
    private final boolean guaranteed;
    // Reserved for rewards that must be collected once before duplicates are allowed.
    private final boolean uniqueUntilComplete;
    private final @Nullable ConfigItemBuilder previewItem;

    @Setter
    private @Nullable ItemStack[] items;

    public @NotNull ItemStack getPreview() {
        if (this.previewItem != null)
            return this.previewItem.build();

        if (this.items != null)
            for (final ItemStack item : this.items)
                if (item != null && !item.isEmpty())
                    return item.clone();

        return new ItemStack(Material.BARRIER);
    }
}
