package gg.mylittleplanet.skyblock.loot;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record LootReward(double weight,
                         @NotNull List<@NotNull String> actions) {
}
