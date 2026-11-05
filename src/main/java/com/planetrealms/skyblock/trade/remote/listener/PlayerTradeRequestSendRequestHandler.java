package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.trade.remote.communication.PlayerTradeRequestSendRequest;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlayerTradeRequestSendRequest.class)
public class PlayerTradeRequestSendRequestHandler
        implements RequestHandler<PlayerTradeRequestSendRequest, Boolean> {
    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull PlayerTradeRequestSendRequest event) {
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                final boolean created = INSTANCE.getTradeRequestManager()
                        .addRequest(event.getPlayerId(), event.getSourceInfo());
                result.complete(created);
            } catch (Exception ex) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE,
                        "Failed to forward trade request to " + event.getPlayerId(), ex);
                result.complete(false);
            }
        }));
        return result;
    }
}
