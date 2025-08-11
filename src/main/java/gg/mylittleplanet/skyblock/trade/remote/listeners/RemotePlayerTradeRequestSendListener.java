package gg.mylittleplanet.skyblock.trade.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.trade.remote.events.RemotePlayerTradeRequestSendEvent;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemotePlayerTradeRequestSendEvent.class)
public class RemotePlayerTradeRequestSendListener implements EventSubscriber<RemotePlayerTradeRequestSendEvent> {

    @Override
    public void onEvent(@NotNull RemotePlayerTradeRequestSendEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getTradeRequestManager().addRequest(event.getTargetPlayerId(), event.getSourceInfo());
    }
}
