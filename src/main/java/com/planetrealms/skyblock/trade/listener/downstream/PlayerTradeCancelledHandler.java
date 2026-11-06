package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.trade.PlayerTradeCancelledNotification;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlayerTradeCancelledNotification.class)
public class PlayerTradeCancelledHandler implements NotificationHandler<PlayerTradeCancelledNotification> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void handle(@NotNull PlayerTradeCancelledNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ ->
                this.tradeManager.finishCancelled(event.getTradeId())
        ));
    }
}
