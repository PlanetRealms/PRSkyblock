package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.event.RemoteAiChatFilterActionEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteAiChatFilterActionEvent.class)
public class RemoteAiChatFilterActionListener implements SkyblockRemoteEventSubscriber<RemoteAiChatFilterActionEvent> {

    @Override
    public void onEventInternal(@NotNull final RemoteAiChatFilterActionEvent event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().handleRemoteAction(event);
    }
}
