package gg.mylittleplanet.skyblock.leaderboard;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// I can't use the remote wrappers because the references here use projections
public record LeaderboardEntry(@NotNull UUID uniqueId,
                               @NotNull String name,
                               double value) {

    public static @NotNull LeaderboardEntry forPlayerEconomy(@NotNull MLPPlayer player, @NotNull MLPEconomyType economyType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getPlayerName(),
                player.getCurrency(economyType)
        );
    }

    public static @NotNull LeaderboardEntry forPlayerEconomy(@NotNull RemotePlayerData playerData, @NotNull MLPEconomyType economyType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getPlayerName(),
                playerData.getBalance(economyType)
        );
    }

    public static @NotNull LeaderboardEntry forCustomLeaderboard(@NotNull MLPPlayer player, @NotNull String leaderboardType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getPlayerName(),
                player.getCustomLeaderboardValue(leaderboardType)
        );
    }

    public static @NotNull LeaderboardEntry forCustomLeaderboard(@NotNull RemotePlayerData playerData, @NotNull String leaderboardType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getPlayerName(),
                playerData.getCustomLeaderboardValue(leaderboardType)
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull PlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        final String owner = INSTANCE.getPlayerManager().getPlayerNameByIdSafe(planetId);

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getTotalPoints()
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull RemotePlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        final String owner = INSTANCE.getPlayerManager().getPlayerNameByIdSafe(planetId);

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getTotalPoints()
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull PlanetData entry, @NotNull PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        final String owner = INSTANCE.getPlayerManager().getPlayerNameByIdSafe(planetId);

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getSource(skillType.getSourceType()).getTotalPoints()
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull RemotePlanetData entry, @NotNull PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        final String owner = INSTANCE.getPlayerManager().getPlayerNameByIdSafe(planetId);

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getSource(skillType.getSourceType()).getTotalPoints()
        );
    }
}
