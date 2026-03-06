package gg.mylittleplanet.skyblock.player.pet.shard;

import org.jetbrains.annotations.NotNull;

// FIXME probs not needed at all and I can get the config directly by the id saved in the item
public record PetShard(
        @NotNull PetShardConfig config
) {
}
