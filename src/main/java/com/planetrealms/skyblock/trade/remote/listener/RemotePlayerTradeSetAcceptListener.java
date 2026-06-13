package com.planetrealms.skyblock.trade.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.remote.event.RemotePlayerTradeSetAcceptEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlayerTradeSetAcceptEvent.class)
public class RemotePlayerTradeSetAcceptListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeSetAcceptEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeSetAcceptEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                handleAcceptSet(event.getTradeId(), event.getPlayerId(), event.isAccepted())
        ));
    }

    public static void handleAcceptSet(@NotNull UUID tradeId, @NotNull UUID playerId, boolean status) {
        final Trade trade = TRADE_MANAGER.get(tradeId);
        if (trade == null) return;

        trade.getPlayerInstance(playerId).setAccepted(status);
        trade.redraw();
    }
}
