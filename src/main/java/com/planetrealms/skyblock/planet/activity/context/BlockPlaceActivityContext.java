package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Location;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record BlockPlaceActivityContext(
        Material material,
        @Nullable Location location,
        int amount
) implements PlanetActivityContext {
}
