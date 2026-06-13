package com.planetrealms.skyblock.player.remote.listener.tp;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTeleportHandleEvent.class)
public class RemotePlayerTeleportHandleListener implements SkyblockRPCRequestSubscriber<RemotePlayerTeleportHandleEvent> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlayerTeleportHandleEvent event) {
        this.teleportManager.addTeleportData(event.getPlayerId(), event.getTeleportData());
        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}
