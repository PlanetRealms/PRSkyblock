package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record BucketEntityActivityContext(
        EntityType entityType,
        @Nullable String variant,
        int amount
) implements PlanetActivityContext {
}
