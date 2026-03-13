package gg.mylittleplanet.skyblock.player.remote.listener.chat;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.player.remote.event.chat.RemotePlayerPrivateMessageSendEvent;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerPrivateMessageSendEvent.class)
public class RemotePlayerPrivateMessageSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerPrivateMessageSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerPrivateMessageSendEvent event) {
        INSTANCE.getPlayerChatManager().receiveMessage(event);
    }
}
