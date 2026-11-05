package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.remote.communication.chat.PlayerPrivateMessageNotification;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerPrivateMessageNotification.class)
public class PlayerPrivateMessageNotificationHandler implements NotificationHandler<PlayerPrivateMessageNotification> {

    @Override
    public void handle(@NotNull PlayerPrivateMessageNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            INSTANCE.getPlayerChatManager().handlePrivateMessageNotification(event);
        }));
    }
}
