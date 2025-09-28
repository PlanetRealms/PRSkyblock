package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.skyblock.player.pet.skin.item.PetSkinItem;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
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
}
