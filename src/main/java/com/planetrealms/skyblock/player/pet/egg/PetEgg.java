package com.planetrealms.skyblock.player.pet.egg;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.protocol.location.LocationData;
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
    private @NotNull String tierId;
    private float hatchSpeedMultiplier;
}
