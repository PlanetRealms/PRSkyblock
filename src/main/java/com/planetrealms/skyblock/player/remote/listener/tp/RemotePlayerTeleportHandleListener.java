package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTeleportHandleEvent.class)
public class RemotePlayerTeleportHandleListener implements SkyblockRPCRequestSubscriber<RemotePlayerTeleportHandleEvent> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlayerTeleportHandleEvent event) {
        try {
            if (event.getPlayerId() == null || event.getTeleportData() == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TP,
                        "Received RemotePlayerTeleportHandleEvent with null playerId or teleportData"
                );
                return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
            }

            this.teleportManager.addTeleportData(event.getPlayerId(), event.getTeleportData());
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TP,
                    "Failed to process RemotePlayerTeleportHandleEvent for player: " + event.getPlayerId(),
                    ex
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }
    }
}
