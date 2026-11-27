package com.planetrealms.skyblock.planet.activity.context;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record SmithActivityContext(
        @Nullable String trimPattern,
        int amount
) implements PlanetActivityContext {
}
