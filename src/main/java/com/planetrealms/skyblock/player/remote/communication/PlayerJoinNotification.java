package com.planetrealms.skyblock.player.remote.communication;

import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Represents an event that is triggered when a remote player joins the server and their data is loaded.
 * The old player name will be null if the player is joining for the first time.
 * It might also be same as the new player name if the player has not changed their name.
 */
@Getter
public class PlayerJoinNotification extends PlayerNotification {
    private final @NotNull RemotePlayerData remotePlayerData;
    private final @Nullable String oldPlayerName;
    private final boolean initialJoin;

    public PlayerJoinNotification(@NotNull RemotePlayerData remotePlayerData,
                                 @Nullable String oldPlayerName,
                                 boolean initialJoin) {
        super(remotePlayerData.getPlayerId());
        this.remotePlayerData = remotePlayerData;
        this.oldPlayerName = oldPlayerName;
        this.initialJoin = initialJoin;
    }
}
