package com.planetrealms.skyblock.player.remote.event.tp;

import com.planetrealms.skyblock.player.remote.event.RemotePlayerEvent;
import com.planetrealms.skyblock.player.tp.TPRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlayerTPRequestDeniedEvent extends RemotePlayerEvent {
    private final @NotNull TPRequest request;
    private final @NotNull String targetServer;

    public RemotePlayerTPRequestDeniedEvent(@NotNull UUID senderId,
                                            @NotNull TPRequest request,
                                            @NotNull String targetServer) {
        super(senderId);
        this.request = request;
        this.targetServer = targetServer;
    }

}
