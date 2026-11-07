package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.ai.chat.ProtocolAiChatUsageData;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.communication.ai.AiChatUsageRequest;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(AiChatUsageRequest.class)
public final class AiChatUsageRequestHandler implements RequestHandler<AiChatUsageRequest, ProtocolAiChatUsageData> {
    @Override
    public CompletableFuture<ProtocolAiChatUsageData> handle(AiChatUsageRequest request) {
        return CompletableFuture.completedFuture(
                INSTANCE.getPlayerChatManager().getAiChatFilterManager().getStatistics()
        );
    }
}
