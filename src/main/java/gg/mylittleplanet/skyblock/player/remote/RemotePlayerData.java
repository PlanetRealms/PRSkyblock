package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a limited view of {@link MLPPlayer}, primarily used for sending data about the player
 * to other servers or clients without sending the entire player data.
 */
@Getter
@Unmodifiable
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class RemotePlayerData {
    private final @NotNull UUID playerId;
    private final @NotNull UUID planetId;
    private final String playerName;

    private final @NotNull Map<@NotNull MLPEconomyType, @NotNull Long> currencies;

    private final @Nullable UUID memberPlanet;
    private final @NotNull Set<@NotNull UUID> blockedPlayers;
    private final boolean paymentsEnabled;
    private final boolean tpaEnabled;

    // is saved on player quit
    private final long lastSeenTimestamp;

    private final @NotNull Map<@NotNull String, @NotNull Double> customLeaderboardValues;
    private final @NotNull Set<@NotNull Booster> boosters;

    public long getBalance(@NotNull MLPEconomyType economyType) {
        return this.currencies.getOrDefault(economyType, 0L);
    }

    public double getCustomLeaderboardValue(@NotNull String customLeaderboard) {
        return this.customLeaderboardValues.getOrDefault(customLeaderboard, 0.0);
    }

    public static @NotNull RemotePlayerData of(@NotNull MLPPlayer player) {
        final UUID playerId = player.getPlayerId();
        return new RemotePlayerData(
                playerId,
                MLPSkyblock.INSTANCE.getPlayerManager().getPlanetIdForPlayer(playerId),
                player.getPlayerName(),
                player.getCurrencies(),
                player.getMemberPlanet(),
                player.getBlockedPlayers(),
                player.isPaymentsEnabled(),
                player.isTpaEnabled(),
                player.getLastSeenTimestamp(),
                player.getCustomLeaderboardValues(),
                player.getBoosters()
        );
    }
}
