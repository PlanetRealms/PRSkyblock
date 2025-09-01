package gg.mylittleplanet.skyblock.planet.spawners;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.*;
import org.bukkit.entity.EntityType;
import org.jetbrains.annotations.NotNull;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class PlanetSpawner {

    private @NotNull LocationData locationData;
    private @NotNull EntityType entityType;
    private int stack;

}
