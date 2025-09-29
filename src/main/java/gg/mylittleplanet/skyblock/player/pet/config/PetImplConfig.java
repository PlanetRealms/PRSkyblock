package gg.mylittleplanet.skyblock.player.pet.config;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

public record PetImplConfig(
        @NotNull String id,
        float chance,
        @NotNull Map<@NotNull String, @NotNull PetImplTypeConfig> types
) {
}
