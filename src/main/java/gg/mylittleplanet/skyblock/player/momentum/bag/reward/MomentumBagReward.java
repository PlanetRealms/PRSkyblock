package gg.mylittleplanet.skyblock.player.momentum.bag.reward;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record MomentumBagReward(
        @NotNull ConfigItemBuilder previewItem,
        @NotNull List<@NotNull String> actions,
        double chance
) {}
