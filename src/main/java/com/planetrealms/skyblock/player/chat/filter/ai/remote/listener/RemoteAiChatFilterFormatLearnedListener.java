package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.event.RemoteAiChatFilterFormatLearnedEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteAiChatFilterFormatLearnedEvent.class)
public class RemoteAiChatFilterFormatLearnedListener implements SkyblockRemoteEventSubscriber<RemoteAiChatFilterFormatLearnedEvent> {

    @Override
    public void onEventInternal(@NotNull final RemoteAiChatFilterFormatLearnedEvent event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().addRemoteFormat(
                event.getSeparators(),
                event.isRepeatedCharacters(),
                event.getSubstitutions()
        );
    }
}
