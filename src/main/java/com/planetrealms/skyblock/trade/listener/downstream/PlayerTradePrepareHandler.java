package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.communication.trade.PlayerTradePrepareRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.toolkit.task.Tasks;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlayerTradePrepareRequest.class)
public final class PlayerTradePrepareHandler implements RequestHandler<PlayerTradePrepareRequest, Boolean> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public CompletableFuture<Boolean> handle(PlayerTradePrepareRequest request) {
        final CompletableFuture<Boolean> response = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                response.complete(
                        this.tradeManager.verifyEscrow(
                                request.getTradeId(),
                                request.getPlayerId(),
                                request.getSnapshot()
                        )
                );
            } catch (Exception error) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TRADE,
                        "Failed to verify reserved assets for trade " + request.getTradeId(),
                        error
                );
                response.complete(false);
            }
        }));
        return response;
    }
}
