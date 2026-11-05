package com.planetrealms.skyblock.server.remote.listener;

import com.google.common.collect.BiMap;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.skyblock.server.remote.communication.ServerStateSnapshotRequest;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ServerStateSnapshotRequest.class)
public final class ServerStateSnapshotRequestHandler implements RequestHandler<ServerStateSnapshotRequest, Boolean> {
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    @Override
    public CompletableFuture<Boolean> handle(ServerStateSnapshotRequest request) {
        return ForwardRequestExecution.onMainThread(() -> {
            final String originServerId = request.getOriginInstanceId();

            this.remoteServerManager.add(originServerId, request.getServerData());
            this.remotePlanetManager.add(originServerId, request.getRemotePlanetDataSet());

            final BiMap<UUID, RemotePlayerData> players = request.getPlayerIdToDataMap();
            players.forEach((playerId, data) -> {
                this.playerManager.updateCachedDatabasePlayerName(playerId, data.getPlayerName(), null);
                this.playerManager.addOnlinePlayer(originServerId, data);
            });

            request.getPendingRequests().forEach(tpRequest -> {
                if (!this.tpRequestManager.hasTPRequest(
                        tpRequest.targetId(),
                        tpRequest.senderId(),
                        tpRequest.type()
                )) {
                    this.tpRequestManager.addTPRequest(tpRequest);
                }
            });
            return true;
        });
    }
}
