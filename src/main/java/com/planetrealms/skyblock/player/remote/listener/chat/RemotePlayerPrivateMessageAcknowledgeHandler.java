package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageAcknowledgeEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlayerPrivateMessageAcknowledgeEvent.class)
public class RemotePlayerPrivateMessageAcknowledgeHandler implements NotificationHandler<RemotePlayerPrivateMessageAcknowledgeEvent> {

    @Override
    public void handle(@NotNull RemotePlayerPrivateMessageAcknowledgeEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            PlayerChatManager.acknowledgeReplyEvent(event);
        }));
    }
}
