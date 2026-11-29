package com.planetrealms.skyblock.planet.activity.tracker;

import com.planetrealms.morphia.annotations.Entity;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Entity
@Getter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@NotNullByDefault
public class MiscActivityTracker {
    private final Map<DamageCause, Integer> damageHalfHeart = new EnumMap<>(DamageCause.class);
    private final Map<String, Long> durationConditions = new HashMap<>();
    private final Map<String, Integer> regionFertilizes = new HashMap<>();
    private final Set<String> smithTrims = new HashSet<>();
    private final Set<String> completedInventoryKeys = new HashSet<>();
    private int tntDetonated;
    private int enchants;
    private int potionsBrewed;
    private long xpGained;

    public MiscActivityTracker(MiscActivityTracker other) {
        this.damageHalfHeart.putAll(other.damageHalfHeart);
        this.durationConditions.putAll(other.durationConditions);
        this.regionFertilizes.putAll(other.regionFertilizes);
        this.smithTrims.addAll(other.smithTrims);
        this.completedInventoryKeys.addAll(other.completedInventoryKeys);
        this.tntDetonated = other.tntDetonated;
        this.enchants = other.enchants;
        this.potionsBrewed = other.potionsBrewed;
        this.xpGained = other.xpGained;
    }

    public MiscActivityTracker copy() {
        return new MiscActivityTracker(this);
    }

    public void recordDamage(DamageCause cause, boolean halfHeart, int amount) {
        if (amount <= 0 || !halfHeart) return;
        damageHalfHeart.merge(cause, amount, Integer::sum);
    }

    public void recordDuration(String condition, long seconds) {
        if (seconds <= 0) return;
        durationConditions.merge(condition, seconds, Long::sum);
    }

    public void recordFertilize(@Nullable String regionId, int amount) {
        if (amount <= 0) return;
        if (regionId != null)
            regionFertilizes.merge(regionId, amount, Integer::sum);
    }

    public void recordSmith(@Nullable String trimPattern, int amount) {
        if (amount <= 0) return;
        if (trimPattern != null)
            smithTrims.add(trimPattern);
    }

    public void recordInventory(String requirementKey) {
        completedInventoryKeys.add(requirementKey);
    }

    public void recordTnt(int amount) {
        if (amount <= 0) return;
        tntDetonated += amount;
    }

    public void recordEnchant(int amount) {
        if (amount <= 0) return;
        enchants += amount;
    }

    public void recordPotionBrew(int amount) {
        if (amount <= 0) return;
        potionsBrewed += amount;
    }

    public void recordXp(int amount) {
        if (amount <= 0) return;
        xpGained += amount;
    }

    public int getDamage(DamageCause cause, boolean halfHeart) {
        if (halfHeart)
            return damageHalfHeart.getOrDefault(cause, 0);
        return 0;
    }

    public long getDuration(String condition) {
        return durationConditions.getOrDefault(condition, 0L);
    }

    public int getFertilizes(@Nullable String regionId) {
        if (regionId != null)
            return regionFertilizes.getOrDefault(regionId, 0);
        return regionFertilizes.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getSmiths(boolean distinctTrims) {
        return smithTrims.size();
    }

    public boolean hasCompletedInventory(String requirementKey) {
        return completedInventoryKeys.contains(requirementKey);
    }
}
