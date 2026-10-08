package com.planetrealms.skyblock.planet.skills;

import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum PlanetSkillType {
    FARMING(PlanetPointsSourceType.CROPS_FARMED),
    SLAYING(PlanetPointsSourceType.ENTITY_KILLS),
    MINING(PlanetPointsSourceType.BLOCKS_BROKEN),
    FISHING(PlanetPointsSourceType.FISH_CAUGHT);

    private final @NotNull PlanetPointsSourceType sourceType;

    public static @NotNull PlanetSkillType fromSourceType(@NotNull PlanetPointsSourceType sourceType) {
        return switch (sourceType) {
            case CROPS_FARMED -> FARMING;
            case ENTITY_KILLS -> SLAYING;
            case BLOCKS_BROKEN -> MINING;
            case FISH_CAUGHT -> FISHING;
        };
    }

    private static final PlanetSkillType[] vals = values();

    public @NotNull PlanetSkillType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
