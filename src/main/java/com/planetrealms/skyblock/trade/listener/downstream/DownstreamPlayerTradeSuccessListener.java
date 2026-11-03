package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.trade.DownstreamPlayerTradeSuccessEvent;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerTradeSuccessEvent.class)
public class DownstreamPlayerTradeSuccessListener implements ProtocolEventSubscriber<DownstreamPlayerTradeSuccessEvent> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void onEventInternal(@NonNull DownstreamPlayerTradeSuccessEvent event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = this.tradeManager.get(event.getTradeId());
            if (trade == null || trade.isCompleted())
                return;

            this.tradeManager.applySnapshot(event.getSnapshot());
            trade.setCompleted(true);

            final Player player = Bukkit.getPlayer(event.getPlayerId());
            if (player == null) {
                DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE,
                        "Trade participant disconnected before settlement " + event.getTradeId());
                return;
            }

            final PlayerTrade opposing = trade.getOpposingInstance(player.getUniqueId());
            if (opposing == null) return;

            player.closeInventory();
            player.sendMessage(ColorUtils.color(PRMessages.TRADE_SUCCESSFUL.get()));
            INSTANCE.getSounds().get("trade-success").play(player);

            final PlayerTrade ownInstance = trade.getPlayerInstance(player.getUniqueId());
            ownInstance.getItems().forEach(remoteItemStack -> {
                final ItemStack itemStack = remoteItemStack.itemStack();
                player.sendMessage(ColorUtils.color(
                        PRMessages.TRADE_SUMMARY_GIVEN_ENTRY.get(),
                        Placeholder.component("item", ItemStackUtils.getDisplayName(itemStack)
                                .hoverEvent(itemStack)
                        ),
                        Placeholder.parsed("amount", itemStack.getAmount() + ""))
                );
            });

            final long localMoney = ownInstance.getMoneyOffer();
            if (localMoney > 0)
                player.sendMessage(ColorUtils.color(
                        PRMessages.TRADE_SUMMARY_GIVEN_MONEY.get(),
                        Placeholder.parsed("amount", localMoney + "")
                ));

            this.tradeManager.finishSuccessful(trade.getTradeId());
            this.tradeManager.givePlayerItems(player, opposing.getItems(), opposing.getMoneyOffer(), true);

            INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 3L, ctx2 -> this.tradeManager.remove(trade.getTradeId())));
        }));
    }
}
