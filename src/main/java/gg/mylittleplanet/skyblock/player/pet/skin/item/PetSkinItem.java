package gg.mylittleplanet.skyblock.player.pet.skin.item;

import gg.mylittleplanet.skyblock.player.pet.skin.PetSkin;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.skyblock.player.pet.skin.tier.PetSkinTier;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public record PetSkinItem(
        @NotNull String id,
        @NotNull PetSkinSlot slot,
        @NotNull PetSkinTier tier,
        @NotNull ConfigItemBuilder item
) {

    public @NotNull ItemStack getItemStack(@NotNull PetSkin petSkin, int amount) {
        return item.builder()
                .pdcKey(PetSkinItemPDC.SKIN_ID, petSkin.id())
                .pdcKey(PetSkinItemPDC.SKIN_ID, id)
                .amount(amount)
                .build();
    }
}
