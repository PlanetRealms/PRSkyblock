package com.planetrealms.skyblock.player.remote.communication.tp;

import com.planetrealms.skyblock.player.remote.communication.PlayerNotification;
import com.planetrealms.skyblock.player.tp.TPRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered when a player sends a teleport request (TPA) to another player
 */
@Getter
public class PlayerTPARequestNotification extends PlayerNotification {
    private final @NotNull TPRequest tpRequest;
    private final @NotNull String targetServer;

    public PlayerTPARequestNotification(@NotNull UUID senderId,
                                       @NotNull TPRequest tpRequest,
                                       @NotNull String targetServer) {
        super(senderId);
        this.tpRequest = tpRequest;
        this.targetServer = targetServer;
    }
}
