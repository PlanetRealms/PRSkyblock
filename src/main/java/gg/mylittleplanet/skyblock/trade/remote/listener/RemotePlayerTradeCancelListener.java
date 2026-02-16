package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeCancelEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeCancelEvent.class)
public class RemotePlayerTradeCancelListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeCancelEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeCancelEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                handleTradeCancel(event.getTradeId())
        ));
    }

    public static void handleTradeCancel(@NotNull UUID tradeId) {
        final Trade trade = TRADE_MANAGER.getAndRemove(tradeId);
        if (trade == null) return;

        trade.getTradeInstances().values().forEach(instance -> handlePlayerCancel(trade, instance));
    }

    private static void handlePlayerCancel(@NotNull Trade trade, @NotNull PlayerTrade info) {
        final Player player = Bukkit.getPlayer(info.getInfo().playerId());
        if (player == null) return;

        player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.get()));
        trade.setCompleted(true);
        player.closeInventory();

        TRADE_MANAGER.givePlayerItems(player, info.getItems(), info.getMoneyOffer(), false);
    }
}
