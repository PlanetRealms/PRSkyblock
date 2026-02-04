package gg.mylittleplanet.skyblock.player.remote.listener.chat;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.chat.PlayerChatManager;
import gg.mylittleplanet.skyblock.player.remote.event.chat.RemotePlayerChatMessageSendEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerChatMessageSendEvent.class)
public class RemotePlayerChatMessageSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerChatMessageSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerChatMessageSendEvent event) {
        PlayerChatManager.handleRemoteMessage(event);
    }
}
