package gg.mylittleplanet.skyblock.player.momentum.booster;

import org.jetbrains.annotations.NotNull;

public record MomentumBooster(long requiredDuration,
                              long timeout,
                              double multiplier,
                              @NotNull String bossBarMessage) {

}
