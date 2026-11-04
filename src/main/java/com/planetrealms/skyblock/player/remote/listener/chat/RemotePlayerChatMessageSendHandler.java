package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerChatMessageSendEvent;
import org.jetbrains.annotations.NotNull;

@PRNotificationListener(RemotePlayerChatMessageSendEvent.class)
public class RemotePlayerChatMessageSendHandler implements NotificationHandler<RemotePlayerChatMessageSendEvent> {

    @Override
    public void handle(@NotNull RemotePlayerChatMessageSendEvent event) {
        PlayerChatManager.handleRemoteMessage(event);
    }
}
