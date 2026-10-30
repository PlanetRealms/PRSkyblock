package com.planetrealms.skyblock.crate.config;

import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;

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
}
