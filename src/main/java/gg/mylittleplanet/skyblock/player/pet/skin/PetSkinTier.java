package gg.mylittleplanet.skyblock.player.pet.skin;

import org.jetbrains.annotations.NotNull;

public record PetSkinTier(
        @NotNull String id,
        @NotNull String display,
        float chance
) {
}
