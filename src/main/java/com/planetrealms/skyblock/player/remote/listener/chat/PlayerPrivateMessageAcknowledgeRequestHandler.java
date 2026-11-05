package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageAcknowledgeRequest;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerPrivateMessageAcknowledgeRequest.class)
public class PlayerPrivateMessageAcknowledgeRequestHandler implements NotificationHandler<PlayerPrivateMessageAcknowledgeRequest> {

    @Override
    public void handle(@NotNull PlayerPrivateMessageAcknowledgeRequest event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            PlayerChatManager.acknowledgeReplyEvent(event);
        }));
    }
}
