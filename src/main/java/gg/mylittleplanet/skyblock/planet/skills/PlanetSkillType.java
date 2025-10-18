package gg.mylittleplanet.skyblock.planet.skills;

import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum PlanetSkillType {
    FARMING(PlanetPointsSourceType.CROPS_FARMED),
    SLAYING(PlanetPointsSourceType.ENTITY_KILLS),
    MINING(PlanetPointsSourceType.BLOCKS_BROKEN),
    FISHING(PlanetPointsSourceType.FISH_CAUGHT);

    private final @NotNull PlanetPointsSourceType sourceType;

    public static @Nullable PlanetSkillType fromLeaderboardType(@NotNull LeaderboardType type) {
        return switch (type) {
            case PLANET_MINING -> MINING;
            case PLANET_FARMING -> FARMING;
            case PLANET_SLAYING -> SLAYING;
            default -> null;
        };
    }


    private static final PlanetSkillType[] vals = values();

    public @NotNull PlanetSkillType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
