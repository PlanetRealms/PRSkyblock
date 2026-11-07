package com.planetrealms.skyblock.loot.table;

import com.planetrealms.skyblock.loot.table.requirement.LootRequirement;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Set;

@NotNullByDefault
public record LootReward(double weight,
                         Set<LootRequirement> requirements,
                         List<String> actions) {
}
