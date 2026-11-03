package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolRPCEventSubscriber;
import com.planetrealms.protocol.event.trade.DownstreamPlayerTradePrepareEvent;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerTradePrepareEvent.class)
public class DownstreamPlayerTradePrepareListener
        implements ProtocolRPCEventSubscriber<DownstreamPlayerTradePrepareEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull DownstreamPlayerTradePrepareEvent event) {
        final CompletableFuture<RPCResponse<?>> response = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                response.complete(RPCResponse.forEvent(event,
                        this.tradeManager.verifyEscrow(event.getTradeId(), event.getPlayerId(), event.getSnapshot())));
            } catch (Exception ex) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE,
                        "Failed to verify reserved assets for trade " + event.getTradeId(), ex);
                response.complete(RPCResponse.forEvent(event, false));
            }
        }));
        return response;
    }
}
