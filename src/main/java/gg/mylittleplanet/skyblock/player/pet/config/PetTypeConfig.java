package gg.mylittleplanet.skyblock.player.pet.config;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PetTypeConfig(
        @NotNull String model,
        @NotNull ConfigItemBuilder item
) {
}
