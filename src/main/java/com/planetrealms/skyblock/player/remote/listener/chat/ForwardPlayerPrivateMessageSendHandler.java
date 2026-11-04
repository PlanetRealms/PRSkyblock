package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.player.remote.event.chat.ForwardPlayerPrivateMessageSendEvent;
import com.planetrealms.toolkit.task.Tasks;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlayerPrivateMessageSendEvent.class)
public class ForwardPlayerPrivateMessageSendHandler
        implements RequestHandler<ForwardPlayerPrivateMessageSendEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlayerPrivateMessageSendEvent request) {
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                INSTANCE.getPlayerChatManager().receiveMessage(request);
                result.complete(true);
            } catch (Exception error) {
                result.completeExceptionally(error);
            }
        }));
        return result;
    }
}
