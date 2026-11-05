package com.planetrealms.skyblock.player.remote.listener.chat;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageAcknowledgeRequest;

import java.util.concurrent.CompletableFuture;

@PRRequestListener(PlayerPrivateMessageAcknowledgeRequest.class)
public final class PlayerPrivateMessageAcknowledgeRequestHandler implements RequestHandler<PlayerPrivateMessageAcknowledgeRequest, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(PlayerPrivateMessageAcknowledgeRequest request) {
        return INSTANCE.getTaskScheduler().supplySync(INSTANCE, () -> PlayerChatManager.acknowledgeReplyEvent(request));
    }
}
