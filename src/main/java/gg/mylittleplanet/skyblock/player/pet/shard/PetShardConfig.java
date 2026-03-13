package gg.mylittleplanet.skyblock.player.pet.shard;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PetShardConfig(
        @NotNull String id,
        float successChance,
        @NotNull ConfigItemBuilder itemBuilder
) {
}
