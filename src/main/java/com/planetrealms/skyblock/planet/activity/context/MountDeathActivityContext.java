package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record MountDeathActivityContext(
        EntityType entityType,
        DamageCause damageCause,
        int amount
) implements PlanetActivityContext {
}
