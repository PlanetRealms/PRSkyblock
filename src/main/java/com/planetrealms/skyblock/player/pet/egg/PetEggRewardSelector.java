package com.planetrealms.skyblock.player.pet.egg;

import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Selects a configured reward using relative, nonnegative weights.
 * Zero-weight rewards are never selected.
 */
public final class PetEggRewardSelector {
    private PetEggRewardSelector() {
    }

    public static void validate(@NotNull Map<String, Double> rewards) {
        if (rewards.isEmpty())
            throw new IllegalArgumentException("Pet egg must have at least one reward");

        double total = 0;
        for (var entry : rewards.entrySet()) {
            final String id = entry.getKey();
            final Double weight = entry.getValue();
            final int separator = id.indexOf('/');
            if (separator <= 0 || separator == id.length() - 1 || separator != id.lastIndexOf('/'))
                throw new IllegalArgumentException("Invalid pet egg reward id: " + id + " (expected impl/type)");
            if (weight == null || !Double.isFinite(weight) || weight < 0)
                throw new IllegalArgumentException("Invalid pet egg reward weight for " + id);
            total += weight;
        }
        if (!Double.isFinite(total) || total <= 0)
            throw new IllegalArgumentException("Pet egg reward weights must have a positive finite sum");
    }

    /**
     * @param randomUnit a uniformly distributed value in [0, 1)
     */
    public static @NotNull String choose(@NotNull Map<String, Double> rewards, double randomUnit) {
        validate(rewards);
        if (!Double.isFinite(randomUnit) || randomUnit < 0 || randomUnit >= 1)
            throw new IllegalArgumentException("Random value must be in [0, 1)");

        final double total = rewards.values().stream().mapToDouble(Double::doubleValue).sum();
        double target = randomUnit * total;
        String lastEligible = null;
        for (var entry : rewards.entrySet()) {
            final double weight = entry.getValue();
            if (weight == 0) continue;
            lastEligible = entry.getKey();
            if (target < weight) return entry.getKey();
            target -= weight;
        }
        // Guard against floating-point round-off at the upper boundary.
        return lastEligible;
    }
}
