package gg.mylittleplanet.skyblock.loot.table;

import gg.mylittleplanet.commons.random.RandomCollection;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public record LootTable(@NotNull String id,
                        @NotNull Set<@NotNull LootReward> rewards,
                        @NotNull RandomCollection<@NotNull LootReward> weightedTable
) {

    public LootTable(@NotNull String id,
                     @NotNull Set<@NotNull LootReward> rewards) {
        this(id, rewards, new RandomCollection<>());

        rewards.forEach(reward -> this.weightedTable.add(reward.weight(), reward));
    }
}
