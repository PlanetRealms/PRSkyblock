package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.remote.RemoteItemStack;
import com.planetrealms.skyblock.trade.remote.event.RemotePlayerTradeItemAddEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTradeItemAddEvent.class)
public class RemotePlayerTradeItemAddListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeItemAddEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeItemAddEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                handleItemAdd(event.getTradeId(), event.getPlayerId(), event.getItemStack())
        ));
    }

    public static void handleItemAdd(@NotNull UUID tradeId, @NotNull UUID playerId, @NotNull RemoteItemStack itemStack) {
        final Trade trade = TRADE_MANAGER.get(tradeId);
        if (trade == null) return;

        trade.getPlayerInstance(playerId).getItems().add(itemStack);
        trade.redraw();
    }
}
