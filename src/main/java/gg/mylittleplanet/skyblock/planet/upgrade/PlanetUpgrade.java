package gg.mylittleplanet.skyblock.planet.upgrade;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum PlanetUpgrade {
    LEVEL,
    MEMBER_LIMIT,
    BANK_LIMIT,
    CROPS_GROWTH_SPEED,
    GENERATOR_COOLDOWN,
    SPAWNER_TIME,
    SPAWNER_AMOUNT,
    FISHING_TIME;
    
    private final int startingLevel = 1;
}
