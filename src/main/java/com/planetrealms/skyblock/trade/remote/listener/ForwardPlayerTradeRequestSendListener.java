package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.remote.event.ForwardPlayerTradeRequestSendEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlayerTradeRequestSendEvent.class)
public class ForwardPlayerTradeRequestSendListener implements SkyblockRemoteEventSubscriber<ForwardPlayerTradeRequestSendEvent> {

    @Override
    public void onEventInternal(@NotNull ForwardPlayerTradeRequestSendEvent event) {
        INSTANCE.getTradeRequestManager().addRequest(event.getTargetPlayerId(), event.getSourceInfo());
    }
}
