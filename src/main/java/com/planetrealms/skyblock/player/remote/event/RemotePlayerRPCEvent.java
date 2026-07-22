package com.planetrealms.skyblock.player.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class RemotePlayerRPCEvent<T> extends RemoteRPCEvent<T> {
    private final @NotNull UUID playerId;

    public RemotePlayerRPCEvent(@NotNull UUID playerId) {
        this.playerId = playerId;
    }
}
