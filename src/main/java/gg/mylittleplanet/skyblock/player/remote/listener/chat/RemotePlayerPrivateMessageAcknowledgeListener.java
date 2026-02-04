package gg.mylittleplanet.skyblock.player.remote.listener.chat;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.chat.PlayerChatManager;
import gg.mylittleplanet.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageAcknowledgeEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerPrivateMessageAcknowledgeEvent.class)
public class RemotePlayerPrivateMessageAcknowledgeListener implements SkyblockRemoteEventSubscriber<RemotePlayerPrivateMessageAcknowledgeEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerPrivateMessageAcknowledgeEvent event) {
        PlayerChatManager.acknowledgeReplyEvent(event);
    }
}
