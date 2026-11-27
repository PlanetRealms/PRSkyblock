package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record TradeSpendActivityContext(
        Material currency,
        int amount
) implements PlanetActivityContext {
}
