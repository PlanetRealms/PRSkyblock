package com.planetrealms.skyblock.player.remote.communication.tp;

import com.planetrealms.skyblock.player.remote.communication.PlayerNotification;
import com.planetrealms.skyblock.player.tp.TPRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class PlayerTPRequestDeniedNotification extends PlayerNotification {
    private final @NotNull TPRequest request;
    private final @NotNull String targetServer;

    public PlayerTPRequestDeniedNotification(@NotNull UUID senderId,
                                            @NotNull TPRequest request,
                                            @NotNull String targetServer) {
        super(senderId);
        this.request = request;
        this.targetServer = targetServer;
    }

}
