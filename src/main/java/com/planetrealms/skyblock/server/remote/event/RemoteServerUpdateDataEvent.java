package com.planetrealms.skyblock.server.remote.event;

import com.google.common.collect.BiMap;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.TPRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Represents an event that is fired back to the server that sent a RemoteServerStartEvent.
 * This is used so they can be aware of this server existing, and its data.
 */
@RequiredArgsConstructor
@Getter
public class RemoteServerUpdateDataEvent extends RemoteServerEvent {
    private final @NotNull ProtocolServerData serverData;
    private final @NotNull BiMap<@NotNull UUID, @NotNull RemotePlayerData> playerIdToDataMap;
    private final @NotNull Set<@NotNull RemotePlanetData> remotePlanetDataSet;
    private final @NotNull List<@NotNull TPRequest> pendingRequests;
}
