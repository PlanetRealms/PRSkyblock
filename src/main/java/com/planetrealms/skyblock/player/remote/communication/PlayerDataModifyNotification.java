package com.planetrealms.skyblock.player.remote.communication;

import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event that is triggered when PRPlayer is updated on a remote server.
 * This is triggered from the server that modifies the player and currently holds the data,
 * and sends it out to other servers to update their remote player data.
 */
@Getter
public class PlayerDataModifyNotification extends PlayerNotification {
    private final @NotNull RemotePlayerData data;

    public PlayerDataModifyNotification(@NotNull RemotePlayerData data) {
        super(data.getPlayerId());
        this.data = data;
    }
}
