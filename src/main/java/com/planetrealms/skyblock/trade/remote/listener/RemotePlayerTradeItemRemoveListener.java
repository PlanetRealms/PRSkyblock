package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.remote.event.RemotePlayerTradeItemRemoveEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTradeItemRemoveEvent.class)
public class RemotePlayerTradeItemRemoveListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeItemRemoveEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeItemRemoveEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                handleItemRemove(event.getTradeId(), event.getPlayerId(), event.getItemId())
        ));
    }

    public static void handleItemRemove(@NotNull UUID tradeId, @NotNull UUID playerId, @NotNull UUID itemId) {
        final Trade trade = TRADE_MANAGER.get(tradeId);
        if (trade == null) return;

        final PlayerTrade playerTrade = trade.getPlayerInstance(playerId);
        if (playerTrade == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TRADE,
                    "Could not remove trade item for player " + playerId + " in trade " + tradeId + " because PlayerTrade instance is null"
            );
            return;
        }

        playerTrade.getItems().removeIf(item -> item.uniqueId().equals(itemId));
        trade.redraw();
    }
}
