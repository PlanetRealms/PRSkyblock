package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record BlockBreakActivityContext(
        Material material,
        @Nullable String tool,
        boolean silkTouch,
        @Nullable String effect,
        int amount
) implements PlanetActivityContext {
}
