package com.planetrealms.skyblock.planet.activity.context;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record DurationActivityContext(
        String condition,
        long seconds
) implements PlanetActivityContext {
}
