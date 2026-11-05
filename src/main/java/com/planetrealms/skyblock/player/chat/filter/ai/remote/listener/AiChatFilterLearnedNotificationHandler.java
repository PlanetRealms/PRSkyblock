package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.communication.AiChatFilterLearnedNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(AiChatFilterLearnedNotification.class)
public class AiChatFilterLearnedNotificationHandler implements NotificationHandler<AiChatFilterLearnedNotification> {

    @Override
    public void handle(@NotNull final AiChatFilterLearnedNotification event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().addRemoteFilter(
                event.getFilter(),
                event.getAlias()
        );
    }
}
