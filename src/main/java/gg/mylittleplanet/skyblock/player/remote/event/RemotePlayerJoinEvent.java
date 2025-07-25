package gg.mylittleplanet.skyblock.player.remote.event;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Represents an event that is triggered when a remote player joins the server.
 * The old player name will be null if the player is joining for the first time.
 * It might also be same as the new player name if the player has not changed their name.
 */
@Getter
public class RemotePlayerJoinEvent extends RemotePlayerEvent {
    private final @NotNull String playerName;
    private final @Nullable String oldPlayerName;

    public RemotePlayerJoinEvent(@NotNull UUID playerId, @NotNull String playerName, @Nullable String oldPlayerName) {
        super(playerId);
        this.playerName = playerName;
        this.oldPlayerName = oldPlayerName;
    }
}
