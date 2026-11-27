package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record ConsumeActivityContext(
        Material material,
        boolean isFood,
        int amount
) implements PlanetActivityContext {
}
