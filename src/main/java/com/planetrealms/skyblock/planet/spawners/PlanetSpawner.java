package com.planetrealms.skyblock.planet.spawners;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.protocol.location.LocationData;
import lombok.*;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

@Getter
@Setter
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor
public class PlanetSpawner {
    private @NotNull LocationData locationData;
    private @NotNull EntityType entityType;
    private int stack;
    private int timeRemaining;
}
