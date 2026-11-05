package com.planetrealms.skyblock.player.remote.communication;

import com.planetrealms.skyblock.remote.communication.SkyblockForwardRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public abstract class PlayerRPCRequest<T> extends SkyblockForwardRequest<T> {
    private final @NotNull UUID playerId;

    public PlayerRPCRequest(@NotNull UUID playerId) {
        this.playerId = playerId;
    }
}
