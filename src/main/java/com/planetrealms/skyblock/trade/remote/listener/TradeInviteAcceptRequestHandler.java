package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.remote.communication.TradeInviteAcceptRequest;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Incoming RPC adapter. TradeManager owns registration and GUI setup. */
@PRRequestListener(TradeInviteAcceptRequest.class)
@NotNullByDefault
public final class TradeInviteAcceptRequestHandler
        implements RequestHandler<TradeInviteAcceptRequest, Boolean> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @Override
    public CompletableFuture<Boolean> handle(TradeInviteAcceptRequest request) {
        return taskScheduler.supplySync(INSTANCE, () ->
                tradeManager.acceptRemoteTrade(request.getTrade())
        ).exceptionally(error -> {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TRADE,
                    "Failed to accept forwarded trade request",
                    error
            );
            return false;
        });
    }
}
