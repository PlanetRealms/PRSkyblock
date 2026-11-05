package com.planetrealms.skyblock.player.remote.communication;

import com.planetrealms.skyblock.remote.communication.SkyblockForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public abstract class PlayerRequest<T> extends SkyblockForwardRequest<T> {
    private final @NotNull UUID playerId;
}
