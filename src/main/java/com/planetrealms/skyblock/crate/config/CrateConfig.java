package com.planetrealms.skyblock.crate.config;

import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

@NotNullByDefault
public record CrateConfig(
        String id,
        String displayName,
        String gui,
        @Unmodifiable List<CrateReward> rewards,
        ConfigItemBuilder keyItem,
        String modelId,
        @Unmodifiable List<LocationData> locations,
        int shardsRequired,
        @Unmodifiable Map<String, CrateSection> sections,
        @Nullable CrateHologramConfig hologram,
        @Nullable CrateInteractionConfig interaction
) {
    public CrateConfig {
        if (sections == null)
            throw new IllegalArgumentException(
                    "Crate " + id + " is missing sections. Add an empty sections object for single-section crates."
            );

        rewards = List.copyOf(rewards);
        locations = List.copyOf(locations);
        // Preserve the JSON order, since the first section is selected by default.
        sections = Collections.unmodifiableMap(new LinkedHashMap<>(sections));
    }

    public CrateConfig withLocations(List<LocationData> locations) {
        return new CrateConfig(
                this.id,
                this.displayName,
                this.gui,
                this.rewards,
                this.keyItem,
                this.modelId,
                locations,
                this.shardsRequired,
                this.sections,
                this.hologram,
                this.interaction
        );
    }

    public String getDefaultSectionId() {
        return this.sections.isEmpty() ? "default" : this.sections.keySet().iterator().next();
    }

    public @Nullable CrateSection getSection(String sectionId) {
        if (this.sections.isEmpty())
            return "default".equals(sectionId)
                    ? new CrateSection(this.displayName, this.shardsRequired, this.rewards)
                    : null;

        return this.sections.get(sectionId);
    }

    public String getSectionKey(String sectionId) {
        return this.sections.isEmpty() ? this.id : this.id + "_" + sectionId;
    }

    @Unmodifiable
    public List<CrateReward> getAllRewards() {
        return this.sections.isEmpty()
                ? this.rewards
                : this.sections.values().stream().flatMap(section -> section.rewards().stream()).toList();
    }

    public @Nullable CrateReward getReward(String id) {
        return this.getAllRewards().stream()
                .filter(reward -> reward.getId().equalsIgnoreCase(id))
                .findFirst()
                .orElse(null);
    }

    public int rollRewardIndex(List<CrateReward> rewards, Predicate<CrateReward> eligible) {
        return this.rollIndex(rewards, reward -> eligible.test(reward) ? reward.getWeight() : 0);
    }

    public int rollOccurrenceIndex(List<CrateReward> rewards) {
        return this.rollIndex(rewards, CrateReward::getOccurrenceWeight);
    }

    private int rollIndex(List<CrateReward> rewards, ToDoubleFunction<CrateReward> weightFunction) {
        double totalWeight = 0;
        for (final CrateReward reward : rewards) {
            final double weight = weightFunction.applyAsDouble(reward);
            if (!Double.isFinite(weight) || weight < 0)
                throw new IllegalArgumentException("Invalid reward weight for " + this.id + "/" + reward.getId());
            totalWeight += weight;
        }

        if (!Double.isFinite(totalWeight) || totalWeight <= 0)
            throw new IllegalArgumentException("Crate " + this.id + " must have positive reward weights");

        double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
        int lastEligible = -1;
        for (int i = 0; i < rewards.size(); i++) {
            final double weight = weightFunction.applyAsDouble(rewards.get(i));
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
