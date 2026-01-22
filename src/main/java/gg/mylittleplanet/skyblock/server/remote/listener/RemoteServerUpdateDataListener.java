package gg.mylittleplanet.skyblock.server.remote.listener;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerUpdateDataEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteServerUpdateDataEvent.class)
public class RemoteServerUpdateDataListener implements SkyblockRemoteEventSubscriber<RemoteServerUpdateDataEvent> {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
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
