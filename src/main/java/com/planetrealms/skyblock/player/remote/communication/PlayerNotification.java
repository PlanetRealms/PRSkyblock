package com.planetrealms.skyblock.player.remote.communication;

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
public abstract class PlayerNotification extends RemoteEvent {
    private final @NotNull UUID playerId;
}
