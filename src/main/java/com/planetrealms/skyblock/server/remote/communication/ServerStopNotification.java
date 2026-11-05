package com.planetrealms.skyblock.server.remote.communication;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

/**
 * Represents an event that is triggered when a remote server stops completely.
 */
@Getter
@RequiredArgsConstructor
public class ServerStopNotification extends ServerNotification {
    private final @NotNull Set<@NotNull UUID> onlinePlayers;
}
