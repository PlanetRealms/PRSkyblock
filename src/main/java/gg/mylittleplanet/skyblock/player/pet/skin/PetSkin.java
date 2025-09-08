package gg.mylittleplanet.skyblock.player.pet.skin;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PetSkin(
        @NotNull String id,
        @NotNull PetSkinTier tier,
        @NotNull ConfigItemBuilder item
) {

    public @NotNull String getDisplayName() {
        return item.getDisplay();
    }
}
