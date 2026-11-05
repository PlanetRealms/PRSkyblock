package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageSendRequest;
import com.planetrealms.toolkit.task.Tasks;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlayerPrivateMessageSendRequest.class)
public class PlayerPrivateMessageSendRequestHandler
        implements RequestHandler<PlayerPrivateMessageSendRequest, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(PlayerPrivateMessageSendRequest request) {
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
