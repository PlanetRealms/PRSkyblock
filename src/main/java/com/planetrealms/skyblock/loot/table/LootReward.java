package com.planetrealms.skyblock.loot.table;

import com.planetrealms.skyblock.loot.table.requirement.LootRequirement;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public record LootReward(double weight,
                         @NotNull Set<@NotNull LootRequirement> requirements,
                         @NotNull List<@NotNull String> actions) {
}
