package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.trade.DownstreamPlayerTradeCancelledEvent;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerTradeCancelledEvent.class)
public class DownstreamPlayerTradeCancelledListener implements ProtocolEventSubscriber<DownstreamPlayerTradeCancelledEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerTradeCancelledEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                this.tradeManager.finishCancelled(event.getTradeId())));
    }
}
