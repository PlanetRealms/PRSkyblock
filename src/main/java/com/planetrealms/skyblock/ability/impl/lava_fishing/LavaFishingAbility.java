package com.planetrealms.skyblock.ability.impl.lava_fishing;

import com.planetrealms.skyblock.ability.Ability;
import lombok.Getter;

@Getter
public class LavaFishingAbility extends Ability {
    private final float timeMultiplier;

    public LavaFishingAbility(float chance, float timeMultiplier) {
        super(chance);
        this.timeMultiplier = timeMultiplier;
    }
}
