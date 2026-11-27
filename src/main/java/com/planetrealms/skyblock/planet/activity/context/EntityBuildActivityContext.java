package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record EntityBuildActivityContext(
        EntityType entityType,
        int amount
) implements PlanetActivityContext {
}
