package com.planetrealms.skyblock.player.pet.egg;

import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
@NotNullByDefault
public class PetEggRewardSelector {

    public String choose(Map<String, Double> rewards) {
        final double totalWeight = rewards.values().stream().mapToDouble(Double::doubleValue).sum();
        double roll = ThreadLocalRandom.current().nextDouble() * totalWeight;

        for (var reward : rewards.entrySet()) {
            roll -= reward.getValue();
            if (roll < 0) return reward.getKey();
        }

        throw new IllegalStateException("No pet egg reward could be selected");
    }
}
