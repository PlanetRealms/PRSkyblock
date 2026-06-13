package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolRPCEventSubscriber;
import com.planetrealms.protocol.event.player.connection.DownstreamPlayerLoadRequestEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerLoadRequestEvent.class)
public class DownstreamPlayerLoadRequestListener implements ProtocolRPCEventSubscriber<DownstreamPlayerLoadRequestEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull DownstreamPlayerLoadRequestEvent event) {
        final UUID playerId = event.getPlayerId();
        final PRPlayer PRPlayer = this.playerManager.get(playerId, true);

        // Failed to load or create player, return false so the proxy won't let the player in
        if (PRPlayer == null)
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));

        PRPlayer.setInitialJoin(event.isInitialJoin());

        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}
