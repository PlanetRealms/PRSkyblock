package gg.mylittleplanet.skyblock.leaderboard;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlanetSkillLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlanetTotalPointsLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum LeaderboardType {
    // Player Leaderboards
    PLAYER_MONEY(new PlayerCurrencyLeaderboard(MLPEconomyType.MONEY)),
    PLAYER_EXP(new PlayerCurrencyLeaderboard(MLPEconomyType.EXP)),
    PLAYER_STARS(new PlayerCurrencyLeaderboard(MLPEconomyType.STARS)),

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
}
