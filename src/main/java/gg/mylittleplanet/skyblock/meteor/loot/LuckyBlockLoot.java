package gg.mylittleplanet.skyblock.meteor.loot;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public record LuckyBlockLoot(double chance,
                             @NotNull List<@NotNull String> actions) {
}
