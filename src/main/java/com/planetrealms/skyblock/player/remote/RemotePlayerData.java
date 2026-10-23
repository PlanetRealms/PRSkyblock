package com.planetrealms.skyblock.player.remote;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a limited view of {@link PRPlayer}, primarily used for sending data about the player
 * to other servers or clients without sending the entire player data.
 */
@Getter
@Unmodifiable
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class RemotePlayerData {
    private final @NotNull UUID playerId;
    private final @NotNull UUID planetId;
    private final String playerName;

    private final @NotNull Map<@NotNull PREconomyType, @NotNull Long> currencies;

    private final @Nullable UUID memberPlanet;
    private final @NotNull Set<@NotNull UUID> blockedPlayers;
    private final boolean paymentsEnabled;
    private final boolean tpaEnabled;

    // is saved on player quit
    private final long lastSeenTimestamp;

    private final @NotNull Map<@NotNull String, @NotNull Double> customLeaderboardValues;
    private final @NotNull Map<@NotNull String, @NotNull String> playerVariables;
    private final @NotNull Set<@NotNull Booster> boosters;

    public long getBalance(@NotNull PREconomyType economyType) {
        return this.currencies.getOrDefault(economyType, 0L);
    }

    public double getCustomLeaderboardValue(@NotNull String customLeaderboard) {
        return this.customLeaderboardValues.getOrDefault(customLeaderboard, 0.0);
    }

    public @Nullable String getPlayerVariable(@NotNull String key) {
        final String normalizedKey = key.toLowerCase(Locale.ROOT);
        final String defaultValue = PlayerVariablesConfig.getDefaultValue(normalizedKey);
        if (defaultValue == null) return null;
        return this.playerVariables == null ? defaultValue
                : this.playerVariables.getOrDefault(normalizedKey, defaultValue);
    }

    public static @NotNull RemotePlayerData of(@NotNull PRPlayer player) {
        final UUID playerId = player.getPlayerId();
        return new RemotePlayerData(
                playerId,
                PRSkyblock.INSTANCE.getPlayerManager().getPlanetIdForPlayer(playerId),
                player.getPlayerName(),
                player.getCurrencies(),
                player.getMemberPlanet(),
                player.getBlockedPlayers(),
                player.isPaymentsEnabled(),
                player.isTpaEnabled(),
                player.getLastSeenTimestamp(),
                player.getCustomLeaderboardValues(),
                player.getPlayerVariables(),
                player.getBoosters()
        );
    }
}
