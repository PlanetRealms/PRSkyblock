package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.event.ProtocolRPCEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerLoadRequestEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerLoadRequestEvent.class)
public class DownstreamPlayerLoadRequestListener implements ProtocolRPCEventSubscriber<DownstreamPlayerLoadRequestEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull DownstreamPlayerLoadRequestEvent event) {
        final UUID playerId = event.getPlayerId();
        final MLPPlayer mlpPlayer = this.playerManager.get(playerId, true);

        // Failed to load or create player, return false so the proxy won't let the player in
        if (mlpPlayer == null)
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));

        mlpPlayer.setInitialJoin(event.isInitialJoin());

        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}
