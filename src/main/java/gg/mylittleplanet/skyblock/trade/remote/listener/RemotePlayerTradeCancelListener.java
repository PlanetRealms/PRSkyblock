package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeCancelEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeCancelEvent.class)
public class RemotePlayerTradeCancelListener implements EventSubscriber<RemotePlayerTradeCancelEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();

    @Override
    public void onEvent(@NotNull RemotePlayerTradeCancelEvent event) throws Throwable {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final Player player = Bukkit.getPlayer(event.getTargetPlayerId());
            if (player == null) return;

            final PlayerTrade trade = this.tradeManager.get(player.getUniqueId());
            if (trade == null) return;

            player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.getValue()));
            this.tradeManager.remove(player.getUniqueId());
            player.closeInventory();

            trade.getItems().forEach(remoteItemStack ->
                    player.getInventory().addItem(remoteItemStack.itemStack()).values()
                            .forEach(itemStack ->
                                    // FIXME add to lost items instead
                                    player.getWorld().dropItemNaturally(player.getLocation(), itemStack)
                            )
            );
        }));
    }
}
