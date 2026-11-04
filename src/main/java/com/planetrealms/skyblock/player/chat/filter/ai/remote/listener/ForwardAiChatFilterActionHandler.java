package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.event.ForwardAiChatFilterActionEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardAiChatFilterActionEvent.class)
public class ForwardAiChatFilterActionHandler implements RequestHandler<ForwardAiChatFilterActionEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardAiChatFilterActionEvent request) {
        return ForwardRequestExecution.onMainThread(() -> {
            this.execute(request);
            return true;
        });
    }


    private void execute(@NotNull final ForwardAiChatFilterActionEvent event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().handleRemoteAction(event);
    }
}
