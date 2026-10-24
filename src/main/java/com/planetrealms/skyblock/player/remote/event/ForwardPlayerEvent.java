package com.planetrealms.skyblock.player.remote.event;

import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public abstract class ForwardPlayerEvent extends ForwardEvent {
    private final @NotNull UUID playerId;
}
