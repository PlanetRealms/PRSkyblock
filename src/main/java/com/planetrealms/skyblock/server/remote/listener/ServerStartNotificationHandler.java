package com.planetrealms.skyblock.server.remote.listener;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.communication.ServerStartNotification;
import com.planetrealms.skyblock.server.remote.communication.ServerStateSnapshotRequest;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRNotificationListener(ServerStartNotification.class)
public class ServerStartNotificationHandler implements NotificationHandler<ServerStartNotification> {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public void handle(@NotNull ServerStartNotification event) {
        final String originServerId = event.getOriginInstanceId();
        this.remoteServerManager.add(originServerId, event.getServerData());

        // RabbitMQ invokes handlers off the main thread. Read Bukkit-owned state
        // synchronously, then publish the snapshot asynchronously.
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            final BiMap<UUID, RemotePlayerData> players = HashBiMap.create();
            Bukkit.getOnlinePlayers().forEach(player -> {
                final UUID playerId = player.getUniqueId();
                final @Nullable PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
                if (prPlayer == null) {
                    return;
                }
                players.put(playerId, RemotePlayerData.of(prPlayer));
            });

            final Set<RemotePlanetData> planets = this.planetManager.getValues().stream()
                    .map(RemotePlanetData::of)
                    .collect(Collectors.toUnmodifiableSet());

            final ServerStateSnapshotRequest snapshot = new ServerStateSnapshotRequest(
                    ProtocolServerData.build(),
                    players,
                    planets,
                    this.tpRequestManager.getPendingRequests()
            );

            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ ->
                    this.requestExecutor
                            .forward(originServerId, snapshot)
                            .whenComplete((received, error) -> {
                                if (error != null) {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.SERVER_CONNECTION,
                                            "Could not deliver startup snapshot to backend " + originServerId,
                                            error
                                    );
                                } else if (!Boolean.TRUE.equals(received)) {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.SERVER_CONNECTION,
                                            "Backend " + originServerId + " rejected startup snapshot"
                                    );
                                }
                            })
            ));
        }));
    }
}
