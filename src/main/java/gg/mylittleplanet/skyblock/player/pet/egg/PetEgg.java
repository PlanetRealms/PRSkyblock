package gg.mylittleplanet.skyblock.player.pet.egg;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Entity
@AllArgsConstructor
@Getter
@NoArgsConstructor
public final class PetEgg {
    private @NotNull LocationData locationData;
    private long hatchTimestamp;
}
