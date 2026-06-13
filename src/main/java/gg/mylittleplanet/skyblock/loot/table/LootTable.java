package gg.mylittleplanet.skyblock.loot.table;

import gg.mylittleplanet.commons.random.RandomCollection;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public record LootTable(@NotNull String id,
                        @NotNull Set<@NotNull LootReward> rewards
) {

    public @Nullable LootReward getDrop(@NotNull Location location) {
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
