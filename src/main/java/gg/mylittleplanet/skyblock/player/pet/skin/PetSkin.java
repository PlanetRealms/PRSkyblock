package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PetSkin(
        @NotNull String id,
        @NotNull PetSkinSlot slot,
        @NotNull PetSkinTier tier,
        @NotNull ConfigItemBuilder item
) {

    public @NotNull ItemStack getItemStack(int amount) {
        return item.builder()
                .pdcKey(PetSkinItemPDC.INSTANCE, id)
                .amount(amount)
                .build();
    }

    public @NotNull String getDisplayName() {
        return item.getDisplay();
    }
}
