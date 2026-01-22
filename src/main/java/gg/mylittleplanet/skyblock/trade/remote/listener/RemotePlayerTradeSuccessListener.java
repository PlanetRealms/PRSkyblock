package gg.mylittleplanet.skyblock.trade.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.event.RemotePlayerTradeSuccessEvent;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(RemotePlayerTradeSuccessEvent.class)
public class RemotePlayerTradeSuccessListener implements SkyblockRemoteEventSubscriber<RemotePlayerTradeSuccessEvent> {

    private final TradeManager tradeManager = MLPSkyblock.INSTANCE.getTradeManager();
    private final TaskScheduler taskScheduler = MLPSkyblock.INSTANCE.getTaskScheduler();

    @Override
    public void onEventInternal(@NotNull RemotePlayerTradeSuccessEvent event) {
        this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
            final Player player = Bukkit.getPlayer(event.getTargetPlayerId());
            if (player == null) return;

            final PlayerTrade trade = this.tradeManager.get(player.getUniqueId());
            if (trade == null) return;

            if (!trade.hasMutualAccept()) return;

            trade.getInventory().setCancelledRemotely(true);
            player.closeInventory();
            this.taskScheduler.schedule(Tasks.later(MLPSkyblock.INSTANCE, 5L, ctx2 -> {
                if (!trade.hasMutualAccept()) return;

                if (!this.tradeManager.has(player.getUniqueId())) return;

                player.sendMessage(ColorUtils.color(MLPMessages.TRADE_SUCCESSFUL.get()));

                trade.getItems().forEach(remoteItemStack -> {
                    final ItemStack itemStack = remoteItemStack.itemStack();
                    player.sendMessage(ColorUtils.color(
                            MLPMessages.TRADE_SUMMARY_GIVEN_ENTRY.get(),
                            Placeholder.component("item", itemStack.displayName()),
                            Placeholder.parsed("amount", itemStack.getAmount() + ""))
                    );

                    final long localMoney = trade.getLocalMoney();
                    if (localMoney > 0)
                        player.sendMessage(ColorUtils.color(
                                MLPMessages.TRADE_SUMMARY_GIVEN_MONEY.get(),
                                Placeholder.parsed("amount", localMoney + "")
                        ));
                });

                this.tradeManager.givePlayerItems(player, trade.getRemoteItems(), trade.getRemoteMoney(), true);
                this.tradeManager.remove(player.getUniqueId());
            }));
        }));
    }
}
