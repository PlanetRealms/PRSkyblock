package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageSendEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerPrivateMessageSendEvent.class)
public class RemotePlayerPrivateMessageSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerPrivateMessageSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerPrivateMessageSendEvent event) {
        INSTANCE.getPlayerChatManager().receiveMessage(event);
    }
}
