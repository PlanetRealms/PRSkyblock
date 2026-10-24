package com.planetrealms.skyblock.player.remote.listener.chat;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.remote.event.chat.ForwardPlayerPrivateMessageSendEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerPrivateMessageSendEvent.class)
public class ForwardPlayerPrivateMessageSendListener implements SkyblockRemoteEventSubscriber<ForwardPlayerPrivateMessageSendEvent> {

    @Override
    public void onEventInternal(@NotNull ForwardPlayerPrivateMessageSendEvent event) {
        INSTANCE.getPlayerChatManager().receiveMessage(event);
    }
}
