package gg.mylittleplanet.skyblock.player.momentum.booster;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public record TemporaryMomentumBooster(@NotNull UUID boosterId,
                                       double multiplier) {
}
