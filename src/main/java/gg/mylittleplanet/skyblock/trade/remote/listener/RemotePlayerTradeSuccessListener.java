package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.gui.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeSuccessEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeSuccessEvent.class)
public class RemotePlayerTradeSuccessListener implements EventSubscriber<RemotePlayerTradeSuccessEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();
    private final TaskScheduler taskScheduler = MLPSkyblock.INSTANCE.getTaskScheduler();

    @Override
    public void onEvent(@NotNull RemotePlayerTradeSuccessEvent event) throws Throwable {
        this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final Player player = Bukkit.getPlayer(event.getTargetPlayerId());
            if (player == null) return;

            final PlayerTrade trade = this.tradeManager.get(player.getUniqueId());
            if (trade == null) return;

            final PlayerTradeGUI inventory = trade.getInventory();
            if (!trade.hasMutualAccept()) {
                inventory.resetCountdown();
                inventory.setCloseable(false);
                inventory.show(player);
                return;
            }

            inventory.setCloseable(true);
            player.closeInventory();
            this.taskScheduler.schedule(Tasks.later(MLPSkyblock.INSTANCE, 10L, ctx2 -> {
                if (!trade.hasMutualAccept()) {
                    inventory.resetCountdown();
                    inventory.setCloseable(false);
                    inventory.show(player);
                    return;
                }

                if (!this.tradeManager.has(player.getUniqueId())) return;

                player.sendMessage(ColorUtils.color(MLPMessages.TRADE_SUCCESSFUL.getValue()));
                trade.getRemoteItems().forEach(remoteItemStack ->
                        player.getInventory().addItem(remoteItemStack.itemStack())
                                .values().forEach(itemStack ->
                                        // FIXME add to lost items instead
                                        player.getWorld().dropItemNaturally(player.getLocation(), itemStack)
                                )
                );
                this.tradeManager.remove(player.getUniqueId());
            }));
        }));
    }
}
