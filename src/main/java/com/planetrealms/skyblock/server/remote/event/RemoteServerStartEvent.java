package com.planetrealms.skyblock.server.remote.event;

import com.planetrealms.protocol.server.ProtocolServerData;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * Represents an event that is triggered when a remote server freshly starts.
 */
@RequiredArgsConstructor
@Getter
public class RemoteServerStartEvent extends RemoteServerEvent {
    private final @NotNull ProtocolServerData serverData;
}
