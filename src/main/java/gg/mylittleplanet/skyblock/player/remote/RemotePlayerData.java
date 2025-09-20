package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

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

    private final long money;
    private final long exp;
    private final long stars;

    // is saved on player quit
    private final long lastSeenTimestamp;
    private final @Nullable LocationData lastLocation;

    public long getBalance(@NotNull MLPEconomyType economyType) {
        return switch (economyType) {
            case MONEY -> this.money;
            case STARS -> this.stars;
            case EXP -> this.exp;
        };
    }

    public static @NotNull RemotePlayerData of(@NotNull MLPPlayer player) {
        final UUID playerId = player.getPlayerId();
        return new RemotePlayerData(
                playerId,
                MLPSkyblock.INSTANCE.getPlayerManager().getPlanetIdForPlayer(playerId),
                player.getPlayerName(),
                player.getMoney(),
                player.getExp(),
                player.getStars(),
                player.getLastSeenTimestamp(),
                player.getLastSeenLocation()
        );
    }
}
