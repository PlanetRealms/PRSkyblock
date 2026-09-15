package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.impl.PlanetSkillLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlanetTotalPointsLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Getter
@RequiredArgsConstructor
public enum LeaderboardType {
    // Player Leaderboards
    PLAYER_MONEY(new PlayerCurrencyLeaderboard(PREconomyType.MONEY)),
    PLAYER_EXP(new PlayerCurrencyLeaderboard(PREconomyType.EXP)),
    PLAYER_STARS(new PlayerCurrencyLeaderboard(PREconomyType.STARS)),

    // Planet Leaderboards
    PLANET_TOTAL_POINTS(new PlanetTotalPointsLeaderboard()),
    PLANET_MINING(new PlanetSkillLeaderboard(PlanetSkillType.MINING)),
    PLANET_FARMING(new PlanetSkillLeaderboard(PlanetSkillType.FARMING)),
    PLANET_SLAYING(new PlanetSkillLeaderboard(PlanetSkillType.SLAYING)),
    PLANET_FISHING(new PlanetSkillLeaderboard(PlanetSkillType.FISHING));

    private final @NotNull AbstractLeaderboard leaderboard;

    private static final LeaderboardType[] PLANET_TYPES = {
            PLANET_TOTAL_POINTS,
            PLANET_MINING,
            PLANET_FARMING,
            PLANET_SLAYING
    };

    private static final LeaderboardType[] PLAYER_TYPES = {
            PLAYER_MONEY,
            PLAYER_EXP,
            PLAYER_STARS
    };

    public static @NotNull LeaderboardType[] getPlanetTypes() {
        return PLANET_TYPES;
    }

    public static @NotNull LeaderboardType[] getPlayerTypes() {
        return PLAYER_TYPES;
    }

    public static @Nullable LeaderboardType parse(@NotNull String name) {
        try {
            return LeaderboardType.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
