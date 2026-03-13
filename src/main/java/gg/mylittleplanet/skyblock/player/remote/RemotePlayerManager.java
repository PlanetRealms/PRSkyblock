package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerDirectConnectServerEvent;
import gg.mylittleplanet.protocol.event.player.connection.UpstreamPlayerRedirectRequestEvent;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportLocationData;
import gg.mylittleplanet.skyblock.player.tp.data.impl.RemoteTeleportPlayerData;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemotePlayerManager {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    /**
     * Switches the player to a remote server of the specified type.
     * This goes through the proxy which determines the best server to send the player to (load balancing, etc.).
     *
     * @param playerId   The UUID of the player to switch.
     * @param serverType The type of remote server to switch to.
     * @return CompletableFuture with the server the player got connected to.
     */
    public @NotNull CompletableFuture<@Nullable String> switchToRemoteServer(@NotNull UUID playerId, @NotNull ProtocolServerType serverType) {
        return INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(new UpstreamPlayerRedirectRequestEvent(
                        playerId,
                        serverType,
                        true
                ))
                .exceptionally(throwable -> {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLAYER_CONNECTION,
                            "Unable to request a remote server type",
                            throwable
                    );
                    return null;
                }); // we don't care about the response here since it's set to true
    }

    /**
     * Teleport a player (can be remote) to a target remote location and server.
     *
     * @param playerId     Player ID to teleport. Can be local or remote, but must be online.
     * @param targetServer Target server to teleport the player to.
     * @param locationData Location data of where to teleport the player.
     */
    public void teleportToRemoteLocation(@NotNull UUID playerId, @NotNull String targetServer, @NotNull LocationData locationData) {
        final RemoteTeleportLocationData teleportData = new RemoteTeleportLocationData(locationData);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServerAndWaitForResponse(
                        new RemotePlayerTeleportHandleEvent(
                                playerId,
                                teleportData
                        ),
                        targetServer
                )
                .thenAccept(response ->
                        INSTANCE.getProxyEventBus().postToUpstream(
                                new UpstreamPlayerDirectConnectServerEvent(
                                        playerId,
                                        targetServer
                                )
                        )
                );
    }

    /**
     * Teleport a player to another player. One of the players needs to be remote, doesn't matter which.
     *
     * @param playerToSendId Player ID of the player to teleport.
     * @param targetPlayerId Player ID of the target player.
     */
    public void teleportToRemotePlayer(@NotNull UUID playerToSendId, @NotNull UUID targetPlayerId) {
        final RemoteTeleportPlayerData teleportData = new RemoteTeleportPlayerData(targetPlayerId);
        final String targetServer = this.playerManager.getServerByPlayerId(targetPlayerId);
        if (targetServer == null) return;

        if (targetServer.equals(INSTANCE.getServerId())) {
            INSTANCE.getPlayerTeleportManager().addTeleportData(playerToSendId, teleportData);
            INSTANCE.getProxyEventBus().postToUpstream(
                    new UpstreamPlayerDirectConnectServerEvent(
                            playerToSendId,
                            targetServer
                    )
            );
            return;
        }

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServerAndWaitForResponse(
                        new RemotePlayerTeleportHandleEvent(
                                playerToSendId,
                                teleportData
                        ),
                        targetServer
                )
                .thenAccept(response ->
                        INSTANCE.getProxyEventBus().postToUpstream(
                                new UpstreamPlayerDirectConnectServerEvent(
                                        playerToSendId,
                                        targetServer
                                )
                        )
                );
    }
}
