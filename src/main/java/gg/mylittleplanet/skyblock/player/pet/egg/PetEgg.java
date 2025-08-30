package gg.mylittleplanet.skyblock.player.pet.egg;

import dev.morphia.annotations.Entity;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.jetbrains.annotations.NotNull;

// FIXME need to add check to disallow breaking block under the egg
// FIXME need config for the different types of eggs
@Entity
public record PetEgg(@NotNull LocationData locationData, long hatchTimestamp) {
}
