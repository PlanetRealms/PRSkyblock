package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerChatMessageSendNotification;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerChatMessageSendNotification.class)
public class PlayerChatMessageSendNotificationHandler implements NotificationHandler<PlayerChatMessageSendNotification> {

    @Override
    public void handle(@NotNull PlayerChatMessageSendNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            PlayerChatManager.handleRemoteMessage(event);
        }));
    }
}
