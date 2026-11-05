package com.planetrealms.skyblock.server.remote.communication;

import com.google.common.collect.BiMap;
import com.planetrealms.protocol.communication.ForwardRequest;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.TPRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Directed backend startup snapshot response, acknowledged after applying it.
 * The message origin identifies the backend that owns the supplied state.
 */
@RequiredArgsConstructor
@Getter
public final class ServerStateSnapshotRequest extends ForwardRequest<Boolean> {
    private final @NotNull ProtocolServerData serverData;
    private final @NotNull BiMap<@NotNull UUID, @NotNull RemotePlayerData> playerIdToDataMap;
    private final @NotNull Set<@NotNull RemotePlanetData> remotePlanetDataSet;
    private final @NotNull List<@NotNull TPRequest> pendingRequests;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
