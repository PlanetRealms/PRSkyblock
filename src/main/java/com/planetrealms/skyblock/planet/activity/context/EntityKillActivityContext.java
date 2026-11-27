package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

@NotNullByDefault
public record EntityKillActivityContext(
        @Nullable EntityType entityType,
        @Nullable Material weapon,
        boolean bareHands,
        int amount
) implements PlanetActivityContext {
}
