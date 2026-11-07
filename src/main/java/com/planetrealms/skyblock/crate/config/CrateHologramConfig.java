package com.planetrealms.skyblock.crate.config;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.List;

@NotNullByDefault
public record CrateHologramConfig(
        double height,
        double lineSpacing,
        @Unmodifiable List<String> lines
) {
    public CrateHologramConfig {
        lines = List.copyOf(lines);
    }
}
