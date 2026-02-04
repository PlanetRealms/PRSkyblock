package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeCancelEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeCancelEvent.class)
public class RemotePlayerTradeCancelListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeCancelEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeCancelEvent event) {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final Player player = Bukkit.getPlayer(event.getTargetPlayerId());
            if (player == null) return;

            final PlayerTrade trade = this.tradeManager.getAndRemove(player.getUniqueId());
            if (trade == null) return;

            player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.get()));
            trade.getInventory().setCancelledRemotely(true);

            player.closeInventory();

            this.tradeManager.givePlayerItems(player, trade.getItems(), trade.getLocalMoney(), false);
        }));
    }
}
