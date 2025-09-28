package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.skyblock.player.pet.skin.slot.PetSkinSlot;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PetSkin(
        @NotNull String id,
        @NotNull ConfigItemBuilder setDisplayItem,
        @NotNull Map<@NotNull PetSkinSlot, @NotNull PetSkinItem> skinItems
) {

    public @NotNull ItemStack getSetDisplayItem(int amount) {
        return setDisplayItem.builder()
                .amount(amount)
                .build();
    }

    public @NotNull String getDisplayName() {
        return setDisplayItem.getDisplay();
    }

}
