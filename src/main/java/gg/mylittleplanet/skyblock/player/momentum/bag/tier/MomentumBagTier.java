package gg.mylittleplanet.skyblock.player.momentum.bag.tier;

import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.skyblock.player.momentum.bag.reward.MomentumBagReward;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public record MomentumBagTier(int itemsToGive,
                              @NotNull Map<@NotNull MomentumBagReward, @NotNull Double> rewards,
                              @NotNull RandomCollection<@NotNull MomentumBagReward> randomCollection
) {

    public MomentumBagTier(int itemsToGive,
                           @NotNull Set<@NotNull MomentumBagReward> rewards) {
        this(itemsToGive, new HashMap<>(), new RandomCollection<>());

        final double sum = rewards.stream()
                .mapToDouble(MomentumBagReward::chance)
                .sum();

        for (MomentumBagReward reward : rewards) {
            this.rewards.put(reward, (reward.chance() / sum) * 100);
            this.randomCollection.add(reward.chance(), reward);
        }
    }
}
