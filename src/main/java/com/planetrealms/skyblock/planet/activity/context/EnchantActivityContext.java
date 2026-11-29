package com.planetrealms.skyblock.planet.activity.context;

import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record EnchantActivityContext(
        int amount
) implements PlanetActivityContext {
}
