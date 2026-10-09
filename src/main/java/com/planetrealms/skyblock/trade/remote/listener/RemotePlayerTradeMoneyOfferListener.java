package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.remote.event.RemotePlayerTradeMoneyOfferEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTradeMoneyOfferEvent.class)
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

        final PlayerTrade playerTrade = trade.getPlayerInstance(playerId);
        if (playerTrade == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TRADE,
                    "Could not set trade money offer for player " + playerId + " in trade " + tradeId + " because PlayerTrade instance is null"
            );
            return;
        }

        playerTrade.setMoneyOffer(value);
        trade.redraw();
    }
}
