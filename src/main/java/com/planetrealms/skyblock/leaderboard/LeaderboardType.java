package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.impl.PlanetSkillLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlanetTotalPointsLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlayerPlaytimeLeaderboard;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum LeaderboardType {
    // Player Leaderboards
    PLAYER_MONEY(new PlayerCurrencyLeaderboard(PREconomyType.MONEY)),
    PLAYER_PLAYTIME(new PlayerPlaytimeLeaderboard()),

    // Planet Leaderboards
    PLANET_TOTAL_POINTS(new PlanetTotalPointsLeaderboard()),
    PLANET_MINING(new PlanetSkillLeaderboard(PlanetSkillType.MINING)),
    PLANET_FARMING(new PlanetSkillLeaderboard(PlanetSkillType.FARMING)),
    PLANET_SLAYING(new PlanetSkillLeaderboard(PlanetSkillType.SLAYING)),
    PLANET_FISHING(new PlanetSkillLeaderboard(PlanetSkillType.FISHING));

    private final @NotNull AbstractLeaderboard leaderboard;

    // The planet hologram rotates through these rankings; the GUI uses the same order.
    private static final LeaderboardType[] PLANET_TYPES = {
            PLANET_TOTAL_POINTS,
            PLANET_MINING,
            PLANET_FARMING,
            PLANET_SLAYING,
            PLANET_FISHING
    };

    private static final LeaderboardType[] PLAYER_TYPES = {
            PLAYER_MONEY,
            PLAYER_PLAYTIME
    };

    public static @NotNull LeaderboardType[] getPlanetTypes() {
        return PLANET_TYPES;
    }

    public static @NotNull LeaderboardType[] getPlayerTypes() {
        return PLAYER_TYPES;
    }
}
