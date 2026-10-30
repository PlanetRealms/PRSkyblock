package com.planetrealms.skyblock.crate.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

@NotNullByDefault
public record CrateConfig(
        String id,
        String displayName,
        String gui,
        List<CrateReward> rewards,
        ConfigItemBuilder keyItem,
        String modelId,
        List<LocationData> locations,
        int shardsRequired
) {
    @UnmodifiableView
    public List<CrateReward> rewards() {
        return Collections.unmodifiableList(this.rewards);
    }

    @UnmodifiableView
    public List<LocationData> locations() {
        return Collections.unmodifiableList(this.locations);
    }

    void replaceLocations(List<LocationData> locations) {
        this.locations.clear();
        this.locations.addAll(locations);
    }

    public @Nullable CrateReward getReward(String id) {
        return this.rewards.stream()
                .filter(reward -> reward.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public int rollRewardIndex(Predicate<CrateReward> eligible) {
        return this.rollIndex(reward -> eligible.test(reward) ? reward.getWeight() : 0);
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
