package com.planetrealms.skyblock.player.pet.egg;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PetEggRewardSelectorTest {

    @Test
    void alwaysSelectsSingleConfiguredReward() {
        final Map<String, Double> rewards = Map.of("alien/common", 100.0);
        assertEquals("alien/common", PetEggRewardSelector.choose(rewards, 0.0));
        assertEquals("alien/common", PetEggRewardSelector.choose(rewards, 0.999999));
    }

    @Test
    void obeysWeightedBoundariesAndSkipsZeroWeight() {
        final Map<String, Double> rewards = new LinkedHashMap<>();
        rewards.put("alien/common", 75.0);
        rewards.put("alien/uncommon", 25.0);
        rewards.put("alien/demon", 0.0);

        assertEquals("alien/common", PetEggRewardSelector.choose(rewards, 0.0));
        assertEquals("alien/common", PetEggRewardSelector.choose(rewards, 0.749));
        assertEquals("alien/uncommon", PetEggRewardSelector.choose(rewards, 0.75));
        assertEquals("alien/uncommon", PetEggRewardSelector.choose(rewards, 0.999));
    }

    @Test
    void rejectsInvalidWeightsAndRewardIds() {
        assertThrows(IllegalArgumentException.class, () -> PetEggRewardSelector.validate(Map.of()));
        assertThrows(IllegalArgumentException.class, () -> PetEggRewardSelector.validate(Map.of("alien/common", 0.0)));
        assertThrows(IllegalArgumentException.class, () -> PetEggRewardSelector.validate(Map.of("alien/common", -1.0)));
        assertThrows(IllegalArgumentException.class, () -> PetEggRewardSelector.validate(Map.of("alien/common", Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> PetEggRewardSelector.validate(Map.of("not-a-pet-id", 1.0)));
        assertThrows(IllegalArgumentException.class, () -> PetEggRewardSelector.choose(Map.of("alien/common", 1.0), 1.0));
    }
}
