package gg.mylittleplanet.skyblock.server.remote.event;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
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
    private final @NotNull RemoteServerData remoteServerData;
    private final @NotNull BiMap<@NotNull UUID, @NotNull RemotePlayerData> playerIdToDataMap;
    private final @NotNull Set<@NotNull RemotePlanetData> remotePlanetDataSet;
    private final @NotNull List<@NotNull TPRequest> pendingRequests;
}
