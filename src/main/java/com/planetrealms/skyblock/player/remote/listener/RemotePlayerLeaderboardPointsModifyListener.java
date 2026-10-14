package com.planetrealms.skyblock.player.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerLeaderboardPointsModifyEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerLeaderboardPointsModifyEvent.class)
public class RemotePlayerLeaderboardPointsModifyListener implements SkyblockRPCRequestSubscriber<RemotePlayerLeaderboardPointsModifyEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlayerLeaderboardPointsModifyEvent event) {
        final UUID playerId = event.getPlayerId();
        final PRPlayer prPlayer = this.playerManager.getFromCache(playerId);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.LEADERBOARDS,
                    String.format("Player with ID %s not found in cache for leaderboard points modify event: %s", playerId, event)
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }

        try {
            prPlayer.setCustomLeaderboardValue(event.getLeaderboardName(), event.getNewValue());

            if (prPlayer.getOnlinePlayer() == null) {
                this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.playerManager.saveValue(prPlayer)));
            }

            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
        } catch (Exception e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.LEADERBOARDS,
                    String.format("Failed to process RemotePlayerLeaderboardPointsModifyEvent for player %s: %s", playerId, e.getMessage())
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }
    }
}
