package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;

/**
 * Represents a limited view of {@link MLPPlayer}, primarily used for sending data about the player
 * to other servers or clients without sending the entire player data.
 */
@Getter
@Unmodifiable
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class RemotePlayerData {
    private final @NotNull UUID playerId;
    private final String playerName;

    private final long money;
    private final long exp;
    private final long stars;

    public long getBalance(@NotNull MLPEconomyType economyType) {
        return switch (economyType) {
            case MONEY -> this.money;
            case STARS -> this.stars;
            case EXP -> this.exp;
        };
    }

    public static @NotNull RemotePlayerData of(@NotNull MLPPlayer player) {
        return new RemotePlayerData(
                player.getPlayerId(),
                player.getPlayerName(),
                player.getMoney(),
                player.getExp(),
                player.getStars()
        );
    }
}
