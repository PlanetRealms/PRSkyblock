package com.planetrealms.skyblock.player.remote.event;

import com.planetrealms.protocol.communication.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an event related to a remote player.
 * This class is the base class for all player-related remote events.
 */
@RequiredArgsConstructor
@Getter
public abstract class RemotePlayerEvent extends RemoteEvent {
    private final @NotNull UUID playerId;
}
