package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public record PetSkin(
        @NotNull String id,
        @NotNull ConfigItemBuilder item,
        @NotNull List<@NotNull PetSkinItem> skinItems
) {

    public @Nullable PetSkinItem getSkinItem(@NotNull String itemId) {
        return skinItems.stream()
                .filter(i -> i.id().equals(itemId))
                .findFirst()
                .orElse(null);
    }

    public @NotNull ItemStack getItem(int amount) {
        return item.builder()
                .amount(amount)
                .build();
    }

    public @NotNull String getDisplayName() {
        return item.getDisplay();
    }

}
