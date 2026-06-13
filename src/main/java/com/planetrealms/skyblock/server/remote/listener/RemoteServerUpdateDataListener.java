package com.planetrealms.skyblock.server.remote.listener;

import com.google.common.collect.BiMap;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.server.remote.event.RemoteServerUpdateDataEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteServerUpdateDataEvent.class)
public class RemoteServerUpdateDataListener implements SkyblockRemoteEventSubscriber<RemoteServerUpdateDataEvent> {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void onEventInternal(@NotNull RemoteServerUpdateDataEvent event) {
        final String originServerId = event.getOriginServerId();
        // First, handle the remote server data.
        this.remoteServerManager.add(originServerId, event.getServerData());

        // Then, we handle planet data.
        this.remotePlanetManager.add(originServerId, event.getRemotePlanetDataSet());

        // Handle the players now.
        final BiMap<UUID, RemotePlayerData> playerIdToNameMap = event.getPlayerIdToDataMap();
        playerIdToNameMap.forEach((playerId, data) -> {
            this.playerManager.updateCachedDatabasePlayerName(playerId, data.getPlayerName(), null);
            this.playerManager.addOnlinePlayer(originServerId, data);
        });

        // Finally, handle TPA.
        event.getPendingRequests().forEach(tpRequestManager::addTPRequest);
    }
}
