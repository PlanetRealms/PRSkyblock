package gg.mylittleplanet.skyblock.planet.skills;

import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum SkillType {
    FARMING(PlanetPointsSourceType.CROPS_FARMED),
    SLAYING(PlanetPointsSourceType.ENTITY_KILLS),
    MINING(PlanetPointsSourceType.BLOCKS_BROKEN);

    private final @NotNull PlanetPointsSourceType sourceType;

    public static @Nullable SkillType fromLeaderboardType(@NotNull LeaderboardType type) {
        return switch (type) {
            case PLANET_MINING -> MINING;
            case PLANET_FARMING -> FARMING;
            case PLANET_SLAYING -> SLAYING;
            default -> null;
        };
    }


    private static final SkillType[] vals = values();

    public @NotNull SkillType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}
