package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.impl.PlanetSkillLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlanetTotalPointsLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import com.planetrealms.skyblock.leaderboard.impl.playtime.PlayerPlaytimeLeaderboard;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

@Getter
@RequiredArgsConstructor
@NotNullByDefault

public enum LeaderboardType {
    // Player Leaderboards
    PLAYER_MONEY("Money", new PlayerCurrencyLeaderboard(PREconomyType.MONEY)),
    PLAYER_PLAYTIME("Playtime", new PlayerPlaytimeLeaderboard()),

    // Planet Leaderboards
    PLANET_TOTAL_POINTS("Total Points", new PlanetTotalPointsLeaderboard()),
    PLANET_MINING("Mining", new PlanetSkillLeaderboard(PlanetSkillType.MINING)),
    PLANET_FISHING("Fishing", new PlanetSkillLeaderboard(PlanetSkillType.FISHING)),
    PLANET_FARMING("Farming", new PlanetSkillLeaderboard(PlanetSkillType.FARMING)),
    PLANET_HUNTING("Hunting", new PlanetSkillLeaderboard(PlanetSkillType.HUNTING)),
    PLANET_SMELTING("Smelting", new PlanetSkillLeaderboard(PlanetSkillType.SMELTING)),
    PLANET_TAMING("Taming", new PlanetSkillLeaderboard(PlanetSkillType.TAMING)),
    PLANET_WOODCUTTING("Woodcutting", new PlanetSkillLeaderboard(PlanetSkillType.WOODCUTTING));

    private final String displayName;
    private final AbstractLeaderboard leaderboard;

    // Planet holograms and the leaderboard GUI use this page order.
    private static final LeaderboardType[] PLANET_TYPES = {
            PLANET_TOTAL_POINTS,
            PLANET_MINING,
            PLANET_FISHING,
            PLANET_FARMING,
            PLANET_HUNTING,
            PLANET_SMELTING,
            PLANET_TAMING,
            PLANET_WOODCUTTING
    };

    private static final LeaderboardType[] PLAYER_TYPES = {
            PLAYER_MONEY,
            PLAYER_PLAYTIME
    };

    public static LeaderboardType[] getPlanetTypes() {
        return PLANET_TYPES;
    }

    public static LeaderboardType[] getPlayerTypes() {
        return PLAYER_TYPES;
    }
}
