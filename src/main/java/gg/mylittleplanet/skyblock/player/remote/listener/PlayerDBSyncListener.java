package gg.mylittleplanet.skyblock.player.remote.listener;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemoteServerUpdateOnlinePlayersDBEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@MLPRemoteListener(eventType = RemoteServerStartEvent.class)
public class PlayerDBSyncListener implements EventSubscriber<RemoteServerStartEvent> {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    // this is done because if the remote server starts after this local server has already
    // been running it won't know about the players which were not yet saved to the database
    // but are currently online on this server
    @Override
    public void onEvent(@NotNull RemoteServerStartEvent event) {
        final BiMap<UUID, RemotePlayerData> playerIdToNameMap = HashBiMap.create();
        Bukkit.getOnlinePlayers().forEach(player -> {
            final UUID playerId = player.getUniqueId();
            final @Nullable MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().getFromCache(playerId);
            if (mlpPlayer == null) return;

            playerIdToNameMap.put(playerId, RemotePlayerData.of(mlpPlayer));
        });

        remoteEventBus.postToServer(new RemoteServerUpdateOnlinePlayersDBEvent(playerIdToNameMap), event.getInstanceId());
    }


    @MLPRemoteListener(eventType = RemoteServerUpdateOnlinePlayersDBEvent.class)
    public static class UpdateAllPlayerDBEventListener implements EventSubscriber<RemoteServerUpdateOnlinePlayersDBEvent> {
        private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

        @Override
        public void onEvent(@NotNull RemoteServerUpdateOnlinePlayersDBEvent event) {
            final BiMap<UUID, RemotePlayerData> playerIdToNameMap = event.getPlayerIdToDataMap();
            playerIdToNameMap.forEach((playerId, data) -> {
                playerManager.updateCachedDatabasePlayerName(playerId, data.getPlayerName(), null);
                playerManager.addOnlinePlayer(event.getInstanceId(), data);
            });
        }
    }
}
