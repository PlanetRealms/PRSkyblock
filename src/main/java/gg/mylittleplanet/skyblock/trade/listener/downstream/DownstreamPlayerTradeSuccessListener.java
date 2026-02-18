package gg.mylittleplanet.skyblock.trade.listener.downstream;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.trade.DownstreamPlayerTradeSuccessEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerTradeSuccessEvent.class)
public class DownstreamPlayerTradeSuccessListener implements ProtocolEventSubscriber<DownstreamPlayerTradeSuccessEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NonNull DownstreamPlayerTradeSuccessEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = this.tradeManager.get(event.getTradeId());
            trade.setCompleted(true);

            final Player player = Bukkit.getPlayer(event.getPlayerId());
            if (player == null) return;

            final PlayerTrade opposing = trade.getOpposingInstance(player.getUniqueId());
            if (opposing == null) return;

            player.closeInventory();
            player.sendMessage(ColorUtils.color(MLPMessages.TRADE_SUCCESSFUL.get()));
            INSTANCE.getSounds().get("trade-success").play(player);

            final PlayerTrade ownInstance = trade.getPlayerInstance(player.getUniqueId());
            ownInstance.getItems().forEach(remoteItemStack -> {
                final ItemStack itemStack = remoteItemStack.itemStack();
                player.sendMessage(ColorUtils.color(
                        MLPMessages.TRADE_SUMMARY_GIVEN_ENTRY.get(),
                        Placeholder.component("item", itemStack.displayName()),
                        Placeholder.parsed("amount", itemStack.getAmount() + ""))
                );
            });

            final long localMoney = ownInstance.getMoneyOffer();
            if (localMoney > 0)
                player.sendMessage(ColorUtils.color(
                        MLPMessages.TRADE_SUMMARY_GIVEN_MONEY.get(),
                        Placeholder.parsed("amount", localMoney + "")
                ));

            this.tradeManager.givePlayerItems(player, opposing.getItems(), opposing.getMoneyOffer(), true);

            INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 3L, ctx2 -> this.tradeManager.remove(trade.getTradeId())));
        }));
    }
}
