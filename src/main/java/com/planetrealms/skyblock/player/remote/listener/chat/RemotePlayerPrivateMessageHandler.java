package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlayerPrivateMessageEvent.class)
public class RemotePlayerPrivateMessageHandler implements NotificationHandler<RemotePlayerPrivateMessageEvent> {

    @Override
    public void handle(@NotNull RemotePlayerPrivateMessageEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            INSTANCE.getPlayerChatManager().handlePrivateMessageNotification(event);
        }));
    }
}
