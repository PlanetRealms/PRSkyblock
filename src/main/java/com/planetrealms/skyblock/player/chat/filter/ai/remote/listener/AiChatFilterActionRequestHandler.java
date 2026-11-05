package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.communication.AiChatFilterActionRequest;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(AiChatFilterActionRequest.class)
public class AiChatFilterActionRequestHandler implements RequestHandler<AiChatFilterActionRequest, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(AiChatFilterActionRequest request) {
        return ForwardRequestExecution.onMainThread(() -> {
            this.execute(request);
            return true;
        });
    }


    private void execute(@NotNull final AiChatFilterActionRequest event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().handleRemoteAction(event);
    }
}
