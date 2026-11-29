package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record FishCatchActivityContext(
        @Nullable Material caughtMaterial,
        boolean waterCatch,
        int amount
) implements PlanetActivityContext {
}
