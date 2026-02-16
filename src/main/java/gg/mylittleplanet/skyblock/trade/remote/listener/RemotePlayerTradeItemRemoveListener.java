package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeItemRemoveEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeItemRemoveEvent.class)
public class RemotePlayerTradeItemRemoveListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeItemRemoveEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeItemRemoveEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            handleItemRemove(event.getTradeId(), event.getPlayerId(), event.getItemId());
        }));
    }

    public static void handleItemRemove(@NotNull UUID tradeId, @NotNull UUID playerId, @NotNull UUID itemId) {
        final Trade trade = TRADE_MANAGER.get(tradeId);
        if (trade == null) return;

        trade.getPlayerInstance(playerId).getItems().removeIf(item -> item.uniqueId().equals(itemId));
        trade.redraw();
    }
}
