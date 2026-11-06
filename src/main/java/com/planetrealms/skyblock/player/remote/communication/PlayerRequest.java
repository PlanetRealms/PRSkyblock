package com.planetrealms.skyblock.player.remote.communication;

import com.planetrealms.protocol.communication.ForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public abstract class PlayerRequest<T> extends ForwardRequest<T> {
    private final @NotNull UUID playerId;
}
