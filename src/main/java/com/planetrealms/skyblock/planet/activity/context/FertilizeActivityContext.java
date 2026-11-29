package com.planetrealms.skyblock.planet.activity.context;

import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record FertilizeActivityContext(
        @Nullable String regionId,
        int amount
) implements PlanetActivityContext {
}
