package com.planetrealms.skyblock.trade.listener.downstream;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.protocol.communication.trade.PlayerTradeSuccessNotification;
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

@PRNotificationListener(PlayerTradeSuccessNotification.class)
public class PlayerTradeSuccessHandler implements NotificationHandler<PlayerTradeSuccessNotification> {
    private final TradeManager tradeManager = INSTANCE.getTradeManager();

    @Override
    public void handle(@NonNull PlayerTradeSuccessNotification event) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Trade trade = this.tradeManager.get(event.getTradeId());
            if (trade == null || !this.tradeManager.beginSettlement(event.getTradeId(), event.getPlayerId()))
                return;

            if (!trade.isCompleted()) {
                this.tradeManager.applySnapshot(event.getSnapshot());
                trade.setCompleted(true);
            }

            final PlayerTrade opposing = trade.getOpposingInstance(event.getPlayerId());
            if (opposing == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TRADE,
                        "Missing opposing trade participant for " + event.getTradeId()
                );
                return;
            }

            final Player player = Bukkit.getPlayer(event.getPlayerId());
            if (player != null) {
                player.closeInventory();
                player.sendMessage(ColorUtils.color(PRMessages.TRADE_SUCCESSFUL.get()));
                INSTANCE.getSounds().get("trade-success").play(player);

                final PlayerTrade own = trade.getPlayerInstance(event.getPlayerId());
                if (own != null) {
                    for (var item : own.getItems()) {
                        final ItemStack stack = item.itemStack();
                        player.sendMessage(ColorUtils.color(
                                PRMessages.TRADE_SUMMARY_GIVEN_ENTRY.get(),
                                Placeholder.component("item", ItemStackUtils.getDisplayName(stack).hoverEvent(stack)),
                                Placeholder.parsed("amount", String.valueOf(stack.getAmount()))
                        ));
                    }
                    if (own.getMoneyOffer() > 0)
                        player.sendMessage(ColorUtils.color(
                                PRMessages.TRADE_SUMMARY_GIVEN_MONEY.get(),
                                Placeholder.parsed("amount", String.valueOf(own.getMoneyOffer()))
                        ));
                }

                this.tradeManager.givePlayerItems(
                        player, 
                        opposing.getItems(),
                        opposing.getMoneyOffer(), 
                        true
                );
            } else {
                this.tradeManager.givePlayerItems(
                        event.getPlayerId(),
                        opposing.getItems(), 
                        opposing.getMoneyOffer()
                );
            }

            this.tradeManager.finishSuccessful(event.getTradeId(), event.getPlayerId());
        }));
    }
}
