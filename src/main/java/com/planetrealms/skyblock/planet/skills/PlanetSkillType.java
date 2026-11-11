package com.planetrealms.skyblock.planet.skills;

import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum PlanetSkillType {
    MINING(PlanetPointsSourceType.BLOCKS_BROKEN),
    FISHING(PlanetPointsSourceType.FISH_CAUGHT),
    FARMING(PlanetPointsSourceType.CROPS_FARMED),
    HUNTING(PlanetPointsSourceType.ENTITY_KILLS),
    SMELTING(PlanetPointsSourceType.ITEMS_SMELTED),
    TAMING(PlanetPointsSourceType.MOBS_TAMED),
    WOODCUTTING(PlanetPointsSourceType.LOGS_CHOPPED);

    private final @NotNull PlanetPointsSourceType sourceType;

    public static @Nullable PlanetSkillType fromLeaderboardType(@NotNull LeaderboardType type) {
        return switch (type) {
            case PLANET_MINING -> MINING;
            case PLANET_FISHING -> FISHING;
            case PLANET_FARMING -> FARMING;
            case PLANET_HUNTING -> HUNTING;
            case PLANET_SMELTING -> SMELTING;
            case PLANET_TAMING -> TAMING;
            case PLANET_WOODCUTTING -> WOODCUTTING;
            default -> null;
        };
    }


    private static final PlanetSkillType[] vals = values();

    public @NotNull PlanetSkillType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
