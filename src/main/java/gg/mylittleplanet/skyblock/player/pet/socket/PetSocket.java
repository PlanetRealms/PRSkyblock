package gg.mylittleplanet.skyblock.player.pet.socket;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PetSocket(
        @NotNull PetSocketConfig config,
        @NotNull List<@NotNull String> appliedShardIds
) {
}
