package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.event.ForwardPlayerLeaderboardPointsModifyEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerLeaderboardPointsModifyEvent.class)
public class ForwardPlayerLeaderboardPointsModifyListener implements SkyblockRPCRequestSubscriber<ForwardPlayerLeaderboardPointsModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlayerLeaderboardPointsModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.LEADERBOARDS,
                    String.format("Player with ID %s not found in cache for leaderboard points modify event: %s", playerId, event)
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }

        prPlayer.setCustomLeaderboardValue(event.getLeaderboardName(), event.getNewValue());

        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}
