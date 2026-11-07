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
        if (displayName == null || rewards == null)
            throw new IllegalArgumentException(
                    "Invalid crate section: expected displayName, shardsRequired and rewards. "
                            + "Update the deployed crates/*.json to match the current configuration."
            );

        rewards = List.copyOf(rewards);
    }
}
