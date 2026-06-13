package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageAcknowledgeEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@PRRemoteListener(RemotePlayerPrivateMessageAcknowledgeEvent.class)
public class RemotePlayerPrivateMessageAcknowledgeListener implements SkyblockRemoteEventSubscriber<RemotePlayerPrivateMessageAcknowledgeEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerPrivateMessageAcknowledgeEvent event) {
        PlayerChatManager.acknowledgeReplyEvent(event);
    }
}
