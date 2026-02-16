package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeItemAddEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeItemAddEvent.class)
public class RemotePlayerTradeItemAddListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeItemAddEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeItemAddEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            handleItemAdd(event.getTradeId(), event.getPlayerId(), event.getItemStack());
        }));
    }

    public static void handleItemAdd(@NotNull UUID tradeId, @NotNull UUID playerId, @NotNull RemoteItemStack itemStack) {
        final Trade trade = TRADE_MANAGER.get(tradeId);
        if (trade == null) return;

        trade.getPlayerInstance(playerId).getItems().add(itemStack);
        trade.redraw();
    }
}
