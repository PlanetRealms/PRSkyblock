package com.planetrealms.skyblock.planet.activity.context;

import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.jetbrains.annotations.NotNullByDefault;

@NotNullByDefault
public record PlayerDamageActivityContext(
        DamageCause damageCause,
        boolean halfHeart,
        int amount
) implements PlanetActivityContext {
}
