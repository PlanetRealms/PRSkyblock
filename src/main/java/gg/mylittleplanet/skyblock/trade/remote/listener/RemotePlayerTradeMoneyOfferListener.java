package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeMoneyOfferEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeMoneyOfferEvent.class)
public class RemotePlayerTradeMoneyOfferListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeMoneyOfferEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeMoneyOfferEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                handleMoneyOfferChange(event.getTradeId(), event.getPlayerId(), event.getMoneyOffer())
        ));
    }

    public static void handleMoneyOfferChange(@NotNull UUID tradeId, @NotNull UUID playerId, long value) {
        final Trade trade = TRADE_MANAGER.get(tradeId);
        if (trade == null) return;

        trade.getPlayerInstance(playerId).setMoneyOffer(value);
        trade.redraw();
    }
}
