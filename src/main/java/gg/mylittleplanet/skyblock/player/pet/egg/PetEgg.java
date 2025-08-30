package gg.mylittleplanet.skyblock.player.pet.egg;

import dev.morphia.annotations.Entity;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.jetbrains.annotations.NotNull;

@Entity
public record PetEgg(@NotNull LocationData locationData, long hatchTimestamp) {
}
