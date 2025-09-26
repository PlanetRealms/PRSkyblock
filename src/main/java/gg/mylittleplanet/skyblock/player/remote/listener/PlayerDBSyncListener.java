package gg.mylittleplanet.skyblock.player.remote.listener;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemoteServerUpdateOnlinePlayersDBEvent;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemoteServerUpdateTPRequestsEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteServerStartEvent.class)
public class PlayerDBSyncListener implements EventSubscriber<RemoteServerStartEvent> {
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    // this is done because if the remote server starts after this local server has already
    // been running it won't know about the players which were not yet saved to the database
    // but are currently online on this server
    @Override
    public void onEvent(@NotNull RemoteServerStartEvent event) {
        final BiMap<UUID, RemotePlayerData> playerIdToNameMap = HashBiMap.create();
        Bukkit.getOnlinePlayers().forEach(player -> {
            final UUID playerId = player.getUniqueId();
            final @Nullable MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(playerId);
            if (mlpPlayer == null) return;

            playerIdToNameMap.put(playerId, RemotePlayerData.of(mlpPlayer));
        });

        final String targetServer = event.getInstanceId();
        remoteEventBus.postToServer(new RemoteServerUpdateOnlinePlayersDBEvent(playerIdToNameMap), targetServer);
        remoteEventBus.postToServer(new RemoteServerUpdateTPRequestsEvent(tpRequestManager.getPendingRequests()), targetServer);
    }

    @MLPRemoteListener(RemoteServerUpdateOnlinePlayersDBEvent.class)
    public static class UpdateAllPlayerDBEventListener implements EventSubscriber<RemoteServerUpdateOnlinePlayersDBEvent> {
        private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        @Override
        public void onEvent(@NotNull RemoteServerUpdateOnlinePlayersDBEvent event) {
            final BiMap<UUID, RemotePlayerData> playerIdToNameMap = event.getPlayerIdToDataMap();
            playerIdToNameMap.forEach((playerId, data) -> {
                playerManager.updateCachedDatabasePlayerName(playerId, data.getPlayerName(), null);
                playerManager.addOnlinePlayer(event.getInstanceId(), data);
            });
        }
    }

    @MLPRemoteListener(RemoteServerUpdateTPRequestsEvent.class)
    public static class UpdateAllTPRequestsEventListener implements EventSubscriber<RemoteServerUpdateTPRequestsEvent> {
        private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

        @Override
        public void onEvent(@NotNull RemoteServerUpdateTPRequestsEvent event) {
            event.getPendingRequests().forEach(tpRequestManager::addTPRequest);
        }
    }
}
