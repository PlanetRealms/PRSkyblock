package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PetTypeConfig(
        @NotNull String id,
        @NotNull String display,
        @NotNull String model,
        float chance,
        @NotNull ConfigItemBuilder item
) {

    public @NotNull ItemStack getItemStack() {
        return PetItem.getItem(this);
    }
}
