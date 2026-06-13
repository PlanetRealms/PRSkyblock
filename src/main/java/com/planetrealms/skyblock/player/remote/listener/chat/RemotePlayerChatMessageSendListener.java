package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.chat.PlayerChatManager;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerChatMessageSendEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@PRRemoteListener(RemotePlayerChatMessageSendEvent.class)
public class RemotePlayerChatMessageSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerChatMessageSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerChatMessageSendEvent event) {
        PlayerChatManager.handleRemoteMessage(event);
    }
}
