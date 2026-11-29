package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record ItemBreakActivityContext(
        Material material,
        int amount
) implements PlanetActivityContext {
}
