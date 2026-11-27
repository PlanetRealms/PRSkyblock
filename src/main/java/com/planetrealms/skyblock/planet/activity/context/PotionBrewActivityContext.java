package com.planetrealms.skyblock.planet.activity.context;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record PotionBrewActivityContext(
        int amount
) implements PlanetActivityContext {
}
