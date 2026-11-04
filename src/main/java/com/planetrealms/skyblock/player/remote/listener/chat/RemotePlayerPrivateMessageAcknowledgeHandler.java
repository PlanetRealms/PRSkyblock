package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageAcknowledgeEvent;
import org.jetbrains.annotations.NotNull;

@PRNotificationListener(RemotePlayerPrivateMessageAcknowledgeEvent.class)
public class RemotePlayerPrivateMessageAcknowledgeHandler implements NotificationHandler<RemotePlayerPrivateMessageAcknowledgeEvent> {

    @Override
    public void handle(@NotNull RemotePlayerPrivateMessageAcknowledgeEvent event) {
        PlayerChatManager.acknowledgeReplyEvent(event);
    }
}
