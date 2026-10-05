package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ai.DownstreamAiChatUsageRequestEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRPCRequestSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamAiChatUsageRequestEvent.class)
public class DownstreamAiChatUsageRequestListener implements SkyblockRPCRequestSubscriber<DownstreamAiChatUsageRequestEvent> {

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(
            @NotNull final DownstreamAiChatUsageRequestEvent event
    ) {
        return CompletableFuture.completedFuture(RPCResponse.forEvent(
                event,
                INSTANCE.getPlayerChatManager().getAiChatFilterManager().getStatistics()
        ));
    }
}
