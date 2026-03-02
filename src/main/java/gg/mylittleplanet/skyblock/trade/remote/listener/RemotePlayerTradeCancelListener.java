package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeCancelEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlayerTradeCancelEvent.class)
public class RemotePlayerTradeCancelListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeCancelEvent> {
    private static final TradeManager TRADE_MANAGER = INSTANCE.getTradeManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeCancelEvent event) {
        handleTradeCancel(event.getTradeId(), event.getPlayerId());
    }

    public static void handleTradeCancel(@NotNull UUID tradeId, @NotNull UUID cancelPlayerId) {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = TRADE_MANAGER.getAndRemove(tradeId);
            if (trade == null)
                return;

            trade.getTradeInstances().values().forEach(instance -> handlePlayerCancel(trade, instance, cancelPlayerId));
            TRADE_MANAGER.remove(tradeId);
            TRADE_MANAGER.getPlayerTradeMap().values().removeIf(playerTrade -> playerTrade.getParentTradeId().equals(tradeId));
        }));
    }

    private static void handlePlayerCancel(@NotNull Trade trade, @NotNull PlayerTrade info, @NotNull UUID cancelPlayerId) {
        final UUID playerId = info.getInfo().playerId();
        if (playerId.equals(cancelPlayerId))
            return;

        final Player player = Bukkit.getPlayer(playerId);
        if (player == null)
            return;

        player.sendMessage(ColorUtils.color(
                MLPMessages.TRADE_CANCELLED.get(),
                Placeholder.parsed("player", INSTANCE.getPlayerManager().getPlayerNameByIdSafe(cancelPlayerId))
        ));

        trade.setCompleted(true);
        player.closeInventory();

        TRADE_MANAGER.givePlayerItems(player, info.getItems(), info.getMoneyOffer(), false);
    }
}
