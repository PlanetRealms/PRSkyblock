package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.ai.chat.ProtocolAiChatUsageData;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ai.DownstreamAiChatUsageRequestEvent;
import com.planetrealms.skyblock.player.chat.filter.ai.AiChatFilterManager;
import com.planetrealms.skyblock.player.chat.filter.ai.AiChatFilterStatistics;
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
        final AiChatFilterManager filterManager = INSTANCE.getPlayerChatManager().getAiChatFilterManager();
        final AiChatFilterStatistics.Snapshot statistics = filterManager.getStatistics();
        final ProtocolAiChatUsageData usage = new ProtocolAiChatUsageData(
                statistics.aiRequests(),
                statistics.completedRequests(),
                statistics.localMatches(),
                statistics.aiViolations(),
                statistics.apiErrors(),
                statistics.inputTokens(),
                statistics.cachedInputTokens(),
                statistics.outputTokens(),
                statistics.totalLatencyMillis(),
                filterManager.getLearnedFilterCount()
        );

        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, usage));
    }
}
