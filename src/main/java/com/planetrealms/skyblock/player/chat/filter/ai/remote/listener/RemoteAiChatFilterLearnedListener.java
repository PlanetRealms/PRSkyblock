package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.event.RemoteAiChatFilterLearnedEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteAiChatFilterLearnedEvent.class)
public class RemoteAiChatFilterLearnedListener implements SkyblockRemoteEventSubscriber<RemoteAiChatFilterLearnedEvent> {

    @Override
    public void onEventInternal(@NotNull final RemoteAiChatFilterLearnedEvent event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().addRemoteFilter(
                event.getFilter(),
                event.getVariant()
        );
    }
}
