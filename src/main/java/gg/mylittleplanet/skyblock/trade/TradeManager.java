package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.skyblock.trade.remote.event.*;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// Player -> Trade Map
public class TradeManager extends DataMapManager<UUID, PlayerTrade> {

    private void postEvent(RemoteEvent remoteEvent, String playerServer) {
        if (playerServer.equals(INSTANCE.getServerId()))
            INSTANCE.getLocalEventBus().post(remoteEvent);
        else
            INSTANCE.getRemoteEventBus().postToServer(remoteEvent, playerServer);
    }

    /**
     * Notify the remote server that an item was added to a trade instance.
     * @param trade Trade instance
     * @param itemStack Item to add
     * @implNote Internal method!
     */
    public void addItem(@NotNull PlayerTrade trade, @NotNull RemoteItemStack itemStack) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeItemAddEvent event = new RemotePlayerTradeItemAddEvent(info.playerId(), itemStack);
        this.postEvent(event, info.playerServer());
    }

    /**
     * Notify the remote server that an item was removed from a trade instance.
     * @param trade Trade instance
     * @param itemStack Item to remove
     * @implNote Internal method!
     */
    public void removeItem(@NotNull PlayerTrade trade, @NotNull RemoteItemStack itemStack) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeItemRemoveEvent event = new RemotePlayerTradeItemRemoveEvent(info.playerId(), itemStack.uniqueId());
        this.postEvent(event, info.playerServer());
    }

    /**
     * Notify the remote server that the money offer was changed.
     * @param trade Trade instance
     * @param moneyOffer New money offer
     * @implNote Internal method!
     */
    public void changeMoneyOffer(@NotNull PlayerTrade trade, long moneyOffer) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeMoneyOfferEvent event = new RemotePlayerTradeMoneyOfferEvent(info.playerId(), moneyOffer);
        this.postEvent(event, info.playerServer());
    }

    /**
     * Notify the remote server that the trade was accepted.
     * @param trade Trade instance
     * @implNote Internal method!
     */
    public void setAccepted(@NotNull PlayerTrade trade) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeSetAcceptEvent event = new RemotePlayerTradeSetAcceptEvent(info.playerId(), trade.isLocalAccept());
        this.postEvent(event, info.playerServer());
    }

    /**
     * Notify the remote server that the trade was a success.
     * @param trade Trade instance
     * @implNote Internal method!
     */
    public void tradeSuccess(@NotNull PlayerTrade trade) {
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeSuccessEvent event = new RemotePlayerTradeSuccessEvent(info.playerId());
        this.postEvent(event, info.playerServer());
    }

    /**
     * Cancel the trade, and notify the remote server that it was cancelled.
     * @param trade Trade instance
     * @implNote Internal method!
     */
    public void cancelTrade(@NotNull PlayerTrade trade) {
        this.remove(trade.getPlayer().getUniqueId());
        final PlayerTradeInfo info = trade.getTargetInfo();

        final RemotePlayerTradeCancelEvent event = new RemotePlayerTradeCancelEvent(info.playerId());
        this.postEvent(event, info.playerServer());
    }

    /**
     * Shut down the trade manager, give items back to the players.
     */
    public void shutdown() {
        this.getValues().forEach(trade ->
                this.addTradeToLostItems(
                        trade.getPlayer(),
                        trade.getItems().stream()
                                .map(RemoteItemStack::itemStack)
                                .toList()
                )
        );
    }

    /**
     * Give the player items from a trade.
     * @param player Player to give the items to
     * @param items Items to give
     * @param moneyOffer Money offer
     * @param notify Whether to notify them of the trade
     * @implNote Internal method!
     */
    public void givePlayerItems(@NotNull Player player, @NotNull Collection<@NotNull RemoteItemStack> items, long moneyOffer, boolean notify) {
        items.forEach(remoteItemStack -> {
            final ItemStack itemStack = remoteItemStack.itemStack();
            if (notify) {
                player.sendMessage(ColorUtils.color(
                        MLPMessages.TRADE_SUMMARY_RECEIVED_ENTRY.get(),
                        Placeholder.component("item", itemStack.displayName()),
                        Placeholder.parsed("amount", itemStack.getAmount() + "")
                ));
                if (moneyOffer > 0)
                    player.sendMessage(ColorUtils.color(
                            MLPMessages.TRADE_SUMMARY_RECEIVED_MONEY.get(),
                            Placeholder.parsed("amount", moneyOffer + "")
                    ));
            }

            MLPEconomyType.MONEY.deposit(player.getUniqueId(), new EconomyContext(EconomyAction.PLAYER_TRADE), moneyOffer);
            final Collection<ItemStack> unAdded = player.getInventory().addItem(itemStack).values();
            if (!unAdded.isEmpty())
                this.addTradeToLostItems(player, unAdded);
        });
    }

    /**
     * Add items from a trade to the lost items.
     * Used for shutting down or when an inventory is full.
     * @param player Player to give the items to
     * @param items Items to give
     * @implNote Internal method!
     */
    public void addTradeToLostItems(@NotNull Player player, @NotNull Collection<@NotNull ItemStack> items) {
        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        mlpPlayer.addLostItems(items);
    }
}
