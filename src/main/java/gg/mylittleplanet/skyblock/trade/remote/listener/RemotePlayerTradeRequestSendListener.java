package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeRequestSendEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeRequestSendEvent.class)
public class RemotePlayerTradeRequestSendListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeRequestSendEvent> {

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeRequestSendEvent event) {
        MLPSkyblock.INSTANCE.getTradeRequestManager().addRequest(event.getTargetPlayerId(), event.getSourceInfo());
    }
}
