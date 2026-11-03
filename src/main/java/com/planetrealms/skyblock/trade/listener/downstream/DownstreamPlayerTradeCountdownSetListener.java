package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.trade.DownstreamPlayerTradeCountdownSetEvent;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.gui.PlayerTradeGUI;
import com.planetrealms.toolkit.task.Tasks;
import org.jspecify.annotations.NonNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerTradeCountdownSetEvent.class)
public class DownstreamPlayerTradeCountdownSetListener implements ProtocolEventSubscriber<DownstreamPlayerTradeCountdownSetEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NonNull DownstreamPlayerTradeCountdownSetEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = this.tradeManager.get(event.getTradeId());
            if (trade == null || trade.isCompleted()) return;

            trade.getTradeInstances().values().forEach(tradeInstance -> {
                final PlayerTradeGUI inventory = tradeInstance.getTradeInventory();
                if (inventory != null) {
                    inventory.setCountdown(event.getCountdown());
                    inventory.redraw();
                }
            });
        }));
    }
}
