package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.skyblock.player.pet.item.PetItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record PetImplTypeConfig(
        @NotNull String typeId,
        @NotNull PetImplConfig implConfig,
        @NotNull String model,
        float chance,
        @NotNull ConfigItemBuilder item
) {

    public @NotNull ItemStack getItemStack() {
        return PetItem.getItem(this);
    }

    // prevent stackoverflow from toString in PetImplConfig
    @Override
    public String toString() {
        return "PetImplTypeConfig{typeId='" + typeId + "', model='" + model + "', chance=" + chance + "}";
    }

    public @NotNull String getDisplayName() {
        return Objects.requireNonNull(item.getDisplay(), "Pet item display is null");
    }
}
