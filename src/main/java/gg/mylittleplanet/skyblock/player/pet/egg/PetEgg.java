package gg.mylittleplanet.skyblock.player.pet.egg;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.protocol.location.LocationData;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Entity
@AllArgsConstructor
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public final class PetEgg {
    private @NotNull LocationData locationData;
    private long hatchTimestamp;
}
