package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerPrivateMessageEvent.class)
public class RemotePlayerPrivateMessageListener implements SkyblockRemoteEventSubscriber<RemotePlayerPrivateMessageEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerPrivateMessageEvent event) {
        INSTANCE.getPlayerChatManager().handlePrivateMessageNotification(event);
    }
}
