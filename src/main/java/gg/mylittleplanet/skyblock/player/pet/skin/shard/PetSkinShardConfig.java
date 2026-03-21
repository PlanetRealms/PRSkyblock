package gg.mylittleplanet.skyblock.player.pet.skin.shard;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

// FIXME these items need to be modifiable at all times!
public record PetSkinShardConfig(
        @NotNull String id,
        float successChance,
        @NotNull ConfigItemBuilder itemBuilder
) {
}
