package com.planetrealms.skyblock.player.chat.filter.ai.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.player.chat.filter.ai.remote.event.ForwardAiChatFilterActionEvent;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardAiChatFilterActionEvent.class)
public class ForwardAiChatFilterActionListener implements SkyblockRemoteEventSubscriber<ForwardAiChatFilterActionEvent> {

    @Override
    public void onEventInternal(@NotNull final ForwardAiChatFilterActionEvent event) {
        INSTANCE.getPlayerChatManager().getAiChatFilterManager().handleRemoteAction(event);
    }
}
