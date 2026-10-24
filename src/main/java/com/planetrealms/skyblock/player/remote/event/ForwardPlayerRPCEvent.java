package com.planetrealms.skyblock.player.remote.event;

import com.planetrealms.skyblock.remote.event.ForwardRPCEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class ForwardPlayerRPCEvent<T> extends ForwardRPCEvent<T> {
    private final @NotNull UUID playerId;

    public ForwardPlayerRPCEvent(@NotNull UUID playerId) {
        this.playerId = playerId;
    }
}
