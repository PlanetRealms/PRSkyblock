package gg.mylittleplanet.skyblock.player.pet.shard;

import org.jetbrains.annotations.NotNull;

public record PetShardConfig(
        @NotNull String id,
        float successChance
) {
}
