package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.remote.event.RemotePlayerTradeRequestSendEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTradeRequestSendEvent.class)
public class RemotePlayerTradeRequestSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeRequestSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeRequestSendEvent event) {
        INSTANCE.getTradeRequestManager().addRequest(event.getTargetPlayerId(), event.getSourceInfo());
    }
}
