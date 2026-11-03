package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.server.remote.ForwardRPCRequestSubscriber;
import com.planetrealms.skyblock.trade.remote.event.ForwardPlayerTradeRequestSendEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerTradeRequestSendEvent.class)
public class ForwardPlayerTradeRequestSendListener
        implements ForwardRPCRequestSubscriber<ForwardPlayerTradeRequestSendEvent> {
    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull ForwardPlayerTradeRequestSendEvent event) {
        final CompletableFuture<RPCResponse<?>> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                final boolean created = INSTANCE.getTradeRequestManager()
                        .addRequest(event.getPlayerId(), event.getSourceInfo());
                result.complete(RPCResponse.forEvent(event, created));
            } catch (Exception ex) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE,
                        "Failed to forward trade request to " + event.getPlayerId(), ex);
                result.complete(RPCResponse.forEvent(event, false));
            }
        }));
        return result;
    }
}
