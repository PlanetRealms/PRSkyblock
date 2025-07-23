package gg.mylittleplanet.skyblock.player.remote;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerStartEvent;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerUpdateAllPlayerDBEvent;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

// FIXME do the same syncing for remote planets
@MLPRemoteListener(eventType = RemoteServerStartEvent.class)
public class PlayerDBSyncListener implements EventSubscriber<RemoteServerStartEvent> {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    // this is done because if the remote server starts after this local server has already
    // been running it won't know about the players which were not yet saved to the database
    // but are currently online on this server
    @Override
    public void onEvent(@NotNull RemoteServerStartEvent event) {
        final BiMap<UUID, String> playerIdToNameMap = HashBiMap.create();
        Bukkit.getOnlinePlayers().forEach(player -> {
            final UUID playerId = player.getUniqueId();
            final String playerName = player.getName();
            playerIdToNameMap.put(playerId, playerName);
        });

        System.out.println("Sending all online players to remote server: " + event.getInstanceId());
        remoteEventBus.postToServer(new RemoteServerUpdateAllPlayerDBEvent(playerIdToNameMap), event.getInstanceId());
    }


    @MLPRemoteListener(eventType = RemoteServerUpdateAllPlayerDBEvent.class)
    public static class UpdateAllPlayerDBEventListener implements EventSubscriber<RemoteServerUpdateAllPlayerDBEvent> {
        private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

        // FIXME is this ever registered when it's a subclass?
        @Override
        public void onEvent(@NotNull RemoteServerUpdateAllPlayerDBEvent event) {
            System.out.println("UPDATE ALL PLAYERS DB EVENT RECEIVED");
            final BiMap<UUID, String> playerIdToNameMap = event.getPlayerIdToNameMap();
            playerIdToNameMap.forEach((playerId, playerName) -> {
                // FIXME can this really be null here?
                playerManager.updateCachedDatabasePlayerName(playerId, playerName, null);
                playerManager.addOnlinePlayer(event.getInstanceId(), playerId, playerName);
            });
        }
    }
}
