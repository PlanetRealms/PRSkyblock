package gg.mylittleplanet.skyblock.player.momentum.booster;

import org.jetbrains.annotations.NotNull;

public record MomentumBooster(long requiredDuration,
                              double multiplier,
                              @NotNull String bossBarMessage) {

}
