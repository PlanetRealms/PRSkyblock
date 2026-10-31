package com.planetrealms.skyblock.player.remote.event;

import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event that is triggered when PRPlayer is updated on a remote server.
 * This is triggered from the server that modifies the player and currently holds the data,
 * and sends it out to other servers to update their remote player data.
 */
@Getter
public class RemotePlayerDataModifyEvent extends RemotePlayerEvent {
    private final @NotNull RemotePlayerData data;
    private final boolean unloading;

    public RemotePlayerDataModifyEvent(@NotNull RemotePlayerData data) {
        this(data, false);
    }

    public RemotePlayerDataModifyEvent(@NotNull RemotePlayerData data, boolean unloading) {
        super(data.getPlayerId());
        this.data = data;
        this.unloading = unloading;
    }
}
