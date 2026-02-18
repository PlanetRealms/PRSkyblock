package gg.mylittleplanet.skyblock.trade.listener.downstream;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.trade.DownstreamPlayerTradeCountdownSetEvent;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jspecify.annotations.NonNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerTradeCountdownSetEvent.class)
public class DownstreamPlayerTradeCountdownSetListener implements ProtocolEventSubscriber<DownstreamPlayerTradeCountdownSetEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NonNull DownstreamPlayerTradeCountdownSetEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = this.tradeManager.get(event.getTradeId());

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
