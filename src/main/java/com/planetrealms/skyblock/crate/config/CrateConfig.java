package com.planetrealms.skyblock.crate.config;

import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToDoubleFunction;

@NotNullByDefault
public record CrateConfig(
        String id,
        String displayName,
        String gui,
        List<CrateReward> rewards
) {
    public CrateReward getReward(String id) {
        return this.rewards.stream()
                .filter(reward -> reward.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public int rollRewardIndex() {
        return this.rollIndex(CrateReward::getWeight);
    }

    public int rollOccurrenceIndex() {
        return this.rollIndex(CrateReward::getOccurrenceWeight);
    }

    private int rollIndex(ToDoubleFunction<CrateReward> weightFunction) {
        double totalWeight = 0;
        for (final CrateReward reward : this.rewards) {
            final double weight = weightFunction.applyAsDouble(reward);
            if (!Double.isFinite(weight) || weight < 0)
                throw new IllegalArgumentException("Invalid reward weight for " + this.id + "/" + reward.getId());
            totalWeight += weight;
        }

        if (!Double.isFinite(totalWeight) || totalWeight <= 0)
            throw new IllegalArgumentException("Crate " + this.id + " must have positive reward weights");

        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        int lastEligible = -1;
        for (int i = 0; i < this.rewards.size(); i++) {
            final double weight = weightFunction.applyAsDouble(this.rewards.get(i));
            if (weight <= 0)
                continue;

            lastEligible = i;
            roll -= weight;
            if (roll < 0)
                return i;
        }

        return lastEligible;
    }
}
