package com.planetrealms.skyblock.player.remote.listener.chat;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.player.remote.event.chat.ForwardPlayerPrivateMessageSendEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlayerPrivateMessageSendEvent.class)
public class ForwardPlayerPrivateMessageSendHandler implements RequestHandler<ForwardPlayerPrivateMessageSendEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlayerPrivateMessageSendEvent request) {
        try {
            this.execute(request);
            return CompletableFuture.completedFuture(true);
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }


    private void execute(@NotNull ForwardPlayerPrivateMessageSendEvent event) {
        INSTANCE.getPlayerChatManager().receiveMessage(event);
    }
}
