package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlayerPrivateMessageEvent.class)
public class RemotePlayerPrivateMessageHandler implements NotificationHandler<RemotePlayerPrivateMessageEvent> {

    @Override
    public void handle(@NotNull RemotePlayerPrivateMessageEvent event) {
        INSTANCE.getPlayerChatManager().handlePrivateMessageNotification(event);
    }
}
