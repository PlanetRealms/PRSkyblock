package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record DistanceActivityContext(
        @Nullable EntityType vehicle,
        boolean swimming,
        boolean onIce,
        boolean continuous,
        long distance
) implements PlanetActivityContext {
}
