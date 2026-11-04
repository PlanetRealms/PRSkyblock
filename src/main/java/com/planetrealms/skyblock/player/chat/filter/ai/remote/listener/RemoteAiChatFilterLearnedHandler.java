package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.event.RemoteAiChatFilterLearnedEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemoteAiChatFilterLearnedEvent.class)
public class RemoteAiChatFilterLearnedHandler implements NotificationHandler<RemoteAiChatFilterLearnedEvent> {

    @Override
    public void handle(@NotNull final RemoteAiChatFilterLearnedEvent event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().addRemoteFilter(
                event.getFilter(),
                event.getAlias()
        );
    }
}
