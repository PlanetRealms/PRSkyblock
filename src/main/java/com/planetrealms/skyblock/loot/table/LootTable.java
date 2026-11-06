package com.planetrealms.skyblock.loot.table;

import com.planetrealms.commons.random.RandomCollection;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

@NotNullByDefault
public record LootTable(String id,
                        Set<LootReward> rewards
) {

    public @Nullable LootReward getDrop(Location location) {
        final RandomCollection<LootReward> viableDrops = new RandomCollection<>();
        for (LootReward reward : this.rewards) {
            if (reward.requirements().stream().allMatch(requirement -> requirement.isMet(location))) {
                viableDrops.add(reward.weight(), reward);
            }
        }

        if (viableDrops.isEmpty()) return null;

        return viableDrops.next();
    }
}
