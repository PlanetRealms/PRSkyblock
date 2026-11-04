package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.trade.PlayerTradeCountdownNotification;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.gui.PlayerTradeGUI;
import com.planetrealms.toolkit.task.Tasks;
import org.jspecify.annotations.NonNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerTradeCountdownNotification.class)
public class PlayerTradeCountdownSetHandler implements NotificationHandler<PlayerTradeCountdownNotification> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void handle(@NonNull PlayerTradeCountdownNotification event) {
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
