package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestSendEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeRequestSendEvent.class)
public class RemotePlayerTradeRequestSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeRequestSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeRequestSendEvent event) {
        INSTANCE.getTradeRequestManager().addRequest(event.getTargetPlayerId(), event.getSourceInfo());
    }
}
