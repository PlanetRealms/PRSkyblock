package gg.mylittleplanet.skyblock.player.pet.egg;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.morphia.annotations.Entity;
import org.jetbrains.annotations.NotNull;

@Entity
public record PetEgg(@NotNull LocationData locationData, long hatchTimestamp) {
}
