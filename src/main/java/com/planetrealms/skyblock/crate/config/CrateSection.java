package com.planetrealms.skyblock.crate.config;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@NotNullByDefault
public record CrateSection(
        String displayName,
        int shardsRequired,
        @Unmodifiable List<CrateReward> rewards
) {
    public CrateSection {
        rewards = List.copyOf(rewards);
    }
}
