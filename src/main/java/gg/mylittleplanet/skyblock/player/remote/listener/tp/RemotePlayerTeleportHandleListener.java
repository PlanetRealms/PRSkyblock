package gg.mylittleplanet.skyblock.player.remote.listener.tp;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.tp.RemotePlayerTeleportHandleEvent;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteRequestSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTeleportHandleEvent.class)
public class RemotePlayerTeleportHandleListener implements SkyblockRemoteRequestSubscriber<RemotePlayerTeleportHandleEvent> {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    @Override
    public CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlayerTeleportHandleEvent event) {
        this.teleportManager.addTeleportData(event.getPlayerId(), event.getTeleportData());
        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}
