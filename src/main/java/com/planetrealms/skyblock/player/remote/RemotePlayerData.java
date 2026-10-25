package com.planetrealms.skyblock.player.remote;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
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
@NotNullByDefault
public final class RemotePlayerData {
    private final UUID playerId;
    private final UUID planetId;
    private final String playerName;

    private final Map<PREconomyType, Long> currencies;

    private final @Nullable UUID memberPlanet;
    private final Set<UUID> blockedPlayers;
    private final boolean paymentsEnabled;
    private final boolean tpaEnabled;

    // is saved on player quit
    private final long lastSeenTimestamp;
    private final long totalPlayTimeMillis;

    private final Map<String, Double> customLeaderboardValues;
    private final Map<String, String> playerVariables;
    private final Set<Booster> boosters;

    public long getBalance(PREconomyType economyType) {
        return this.currencies.getOrDefault(economyType, 0L);
    }

    public double getCustomLeaderboardValue(String customLeaderboard) {
        return this.customLeaderboardValues.getOrDefault(customLeaderboard, 0.0);
    }

    public @Nullable String getPlayerVariable(String key) {
        final String defaultValue = PlayerVariablesConfig.getDefaultValue(key);
        if (defaultValue == null) return null;
        return this.playerVariables.getOrDefault(key, defaultValue);
    }

    public static RemotePlayerData of(PRPlayer player) {
        final var playerName = player.getPlayerName();
        if (playerName == null) 
            throw new IllegalArgumentException(
                    "Player name cannot be null for player: " + player.getPlayerId() + " when creating RemotePlayerData."
                    + " That should not be possible as how can an online player not have a name?"
            );
        
        final UUID playerId = player.getPlayerId();
        return new RemotePlayerData(
                playerId,
                PRSkyblock.INSTANCE.getPlayerManager().getPlanetIdForPlayer(playerId),
                playerName,
                player.getCurrencies(),
                player.getMemberPlanet(),
                player.getBlockedPlayers(),
                player.isPaymentsEnabled(),
                player.isTpaEnabled(),
                player.getLastSeenTimestamp(),
                player.getTotalPlayTimeMillis(),
                player.getCustomLeaderboardValues(),
                player.getPlayerVariables(),
                player.getBoosters()
        );
    }
}
