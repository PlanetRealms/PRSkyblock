package gg.mylittleplanet.skyblock.leaderboard;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public record LeaderboardEntry(@NotNull UUID uniqueId,
                               @NotNull String name,
                               long value,
                               @Nullable String extraData) {

    public static @NotNull LeaderboardEntry forPlayerEconomy(@NotNull MLPPlayer player, @NotNull MLPEconomyType economyType) {
        return new LeaderboardEntry(
                player.getPlayerId(),
                player.getPlayerName(),
                economyType.getBalance(player.getPlayerId()),
                null
        );
    }

    public static @NotNull LeaderboardEntry forPlayerEconomy(@NotNull RemotePlayerData playerData, @NotNull MLPEconomyType economyType) {
        return new LeaderboardEntry(
                playerData.getPlayerId(),
                playerData.getPlayerName(),
                economyType.getBalance(playerData.getPlayerId()),
                null
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull PlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        String owner = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(planetId);
        if (owner == null) owner = "N/A";

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getTotalPoints(),
                null
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull RemotePlanetData entry) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        String owner = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(planetId);
        if (owner == null) owner = "N/A";

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getTotalPoints(),
                null
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull PlanetData entry, @NotNull PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        String owner = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(planetId);
        if (owner == null) owner = "N/A";

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getSource(skillType.getSourceType()).getTotalPoints(),
                null
        );
    }

    public static @NotNull LeaderboardEntry forPlanetPoints(@NotNull RemotePlanetData entry, @NotNull PlanetSkillType skillType) {
        final UUID planetId = entry.getPlanetId();
        final PlanetPoints points = entry.getPoints();

        String owner = MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(planetId);
        if (owner == null) owner = "N/A";

        return new LeaderboardEntry(
                planetId,
                owner,
                points.getSource(skillType.getSourceType()).getTotalPoints(),
                null
        );
    }
}
