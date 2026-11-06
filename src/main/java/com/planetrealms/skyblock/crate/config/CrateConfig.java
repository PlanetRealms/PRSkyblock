package com.planetrealms.skyblock.crate.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import lombok.AccessLevel;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

@Getter
@NotNullByDefault
public final class CrateConfig {
    private String id;
    private String displayName;
    private String gui;
    @Getter(AccessLevel.NONE)
    private List<CrateReward> rewards;
    private ConfigItemBuilder keyItem;
    private String modelId;
    @Getter(AccessLevel.NONE)
    private List<LocationData> locations;
    private int shardsRequired;
    private @Nullable CrateHologramConfig hologram;
    private @Nullable CrateInteractionConfig interaction;

    @Getter(AccessLevel.NONE)
    private transient volatile @Nullable Map<String, CrateReward> rewardsById;

    // Gson populates the config fields after instantiation.
    private CrateConfig() {
    }

    public CrateConfig(
            String id,
            String displayName,
            String gui,
            List<CrateReward> rewards,
            ConfigItemBuilder keyItem,
            String modelId,
            List<LocationData> locations,
            int shardsRequired,
            @Nullable CrateHologramConfig hologram,
            @Nullable CrateInteractionConfig interaction
    ) {
        this.id = id;
        this.displayName = displayName;
        this.gui = gui;
        this.rewards = rewards;
        this.keyItem = keyItem;
        this.modelId = modelId;
        this.locations = locations;
        this.shardsRequired = shardsRequired;
        this.hologram = hologram;
        this.interaction = interaction;
    }

    @UnmodifiableView
    public List<CrateReward> getRewards() {
        return Collections.unmodifiableList(this.rewards);
    }

    @UnmodifiableView
    public List<LocationData> getLocations() {
        return Collections.unmodifiableList(this.locations);
    }

    void replaceLocations(List<LocationData> locations) {
        this.locations.clear();
        this.locations.addAll(locations);
    }

    public @Nullable CrateReward getReward(String id) {
        return this.rewardIndex().get(id.toLowerCase(Locale.ROOT));
    }

    private Map<String, CrateReward> rewardIndex() {
        Map<String, CrateReward> index = this.rewardsById;
        if (index != null)
            return index;

        synchronized (this) {
            index = this.rewardsById;
            if (index == null) {
                final Map<String, CrateReward> byId = new HashMap<>();
                for (final CrateReward reward : this.rewards)
                    byId.putIfAbsent(reward.getId().toLowerCase(Locale.ROOT), reward);

                index = Map.copyOf(byId);
                this.rewardsById = index;
            }
        }

        return index;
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
