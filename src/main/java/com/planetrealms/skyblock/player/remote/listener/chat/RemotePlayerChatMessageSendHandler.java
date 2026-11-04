package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerChatMessageSendEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlayerChatMessageSendEvent.class)
public class RemotePlayerChatMessageSendHandler implements NotificationHandler<RemotePlayerChatMessageSendEvent> {

    @Override
    public void handle(@NotNull RemotePlayerChatMessageSendEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            PlayerChatManager.handleRemoteMessage(event);
        }));
    }
}
