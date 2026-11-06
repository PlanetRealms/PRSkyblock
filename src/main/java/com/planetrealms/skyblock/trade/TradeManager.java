package com.planetrealms.skyblock.trade;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.event.trade.UpstreamPlayerTradeCancelEvent;
import com.planetrealms.protocol.event.trade.UpstreamPlayerTradeSetAcceptEvent;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.trade.remote.RemoteItemStack;
import com.planetrealms.skyblock.trade.remote.event.*;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.trade.remote.listener.RemotePlayerTradeCancelListener.handleTradeCancel;
import static com.planetrealms.skyblock.trade.remote.listener.RemotePlayerTradeSetAcceptListener.handleAcceptSet;

/**
 * Handles trading instance on this local server.
 * Indexed by trade ID. Trade will only exist if this server is involved.
 */
public class TradeManager extends DataMapManager<UUID, Trade> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Getter
    private final @NotNull Map<@NotNull UUID, @NotNull PlayerTrade> playerTradeMap = new HashMap<>();

    public boolean isTradeActive(@NotNull UUID playerId) {
        return this.playerTradeMap.containsKey(playerId);
    }

    public @Nullable PlayerTrade getTradeInstance(@NotNull Player player) {
        return this.playerTradeMap.get(player.getUniqueId());
    }

    public @NotNull Collection<@NotNull PlayerTrade> getTradeInstances() {
        return this.playerTradeMap.values();
    }

    public void addTradeInstance(@NotNull PlayerTrade trade) {
        this.playerTradeMap.put(trade.getInfo().playerId(), trade);
    }

    @Override
    public boolean add(@NonNull UUID key, @NonNull Trade value) {
        final boolean result = super.add(key, value);
        value.getTradeInstances().values().forEach(this::addTradeInstance);

        return result;
    }

    @Override
    public boolean remove(@NonNull UUID key) {
        final Trade trade = this.getAndRemove(key);
        if (trade != null) {
            trade.getTradeInstances().values().forEach(info -> this.playerTradeMap.remove(info.getInfo().playerId()));
            return true;
        }

        return false;
    }

    /**
     * Adds a local item into a trade instance, and propagates it to remote.
     * @param trade     Trade instance
     * @param playerId  Player who added the item
     * @param itemStack Remote itemstack instance
     */
    public void addLocalItem(@NotNull Trade trade, @NotNull UUID playerId, @NotNull RemoteItemStack itemStack) {
        trade.getPlayerInstance(playerId).getItems().add(itemStack);
        trade.redraw();

        final UUID tradeId = trade.getTradeId();
        if (trade.isSameServerTrade()) return;

        final RemotePlayerTradeItemAddEvent event = new RemotePlayerTradeItemAddEvent(tradeId, playerId, itemStack);
        INSTANCE.getRemoteEventBus().postToServer(event, trade.getRemoteServer());
    }

    /**
     * Remove a local item from the trade instance, and propagate it to remote.
     * @param trade     Trade instance
     * @param playerId  Player who removed the item
     * @param itemStack Remote itemstack instance
     */
    public void removeLocalItem(@NotNull Trade trade, @NotNull UUID playerId, @NotNull RemoteItemStack itemStack) {
        trade.getPlayerInstance(playerId).getItems().remove(itemStack);
        trade.redraw();

        final UUID tradeId = trade.getTradeId();
        if (trade.isSameServerTrade()) return;

        final RemotePlayerTradeItemRemoveEvent event = new RemotePlayerTradeItemRemoveEvent(tradeId, playerId, itemStack.uniqueId());
        INSTANCE.getRemoteEventBus().postToServer(event, trade.getRemoteServer());
    }

    /**
     * Change the money offer from a trade instance, and propagate it to remote.
     * @param trade      Trade instance
     * @param playerId   Player who changed the money offer
     * @param moneyOffer New money offer
     */
    public void changeMoneyOffer(@NotNull Trade trade, @NotNull UUID playerId, long moneyOffer) {
        trade.getPlayerInstance(playerId).setMoneyOffer(moneyOffer);
        trade.redraw();

        final UUID tradeId = trade.getTradeId();
        if (trade.isSameServerTrade()) return;

        final RemotePlayerTradeMoneyOfferEvent event = new RemotePlayerTradeMoneyOfferEvent(tradeId, playerId, moneyOffer);
        INSTANCE.getRemoteEventBus().postToServer(event, trade.getRemoteServer());
    }

    /**
     * Communicate the state of accepted in a trade instance to upstream and remote.
     * @param trade Trade instance
     */
    public void communicateTradeAccepted(@NotNull PlayerTrade trade) {
        final UpstreamPlayerTradeSetAcceptEvent event = new UpstreamPlayerTradeSetAcceptEvent(
                trade.getParentTradeId(),
                trade.getInfo().playerId(),
                trade.isAccepted()
        );

        INSTANCE.getProxyEventBus().postToUpstream(event);

        final Trade mainTrade = this.get(trade.getParentTradeId());
        if (mainTrade.isSameServerTrade()) {
            handleAcceptSet(
                    mainTrade.getTradeId(),
                    trade.getInfo().playerId(),
                    trade.isAccepted()
            );
            return;
        }

        final RemotePlayerTradeSetAcceptEvent remoteEvent = new RemotePlayerTradeSetAcceptEvent(
                trade.getInfo().playerId(),
                trade.getParentTradeId(),
                trade.isAccepted()
        );

        INSTANCE.getRemoteEventBus().postToServer(remoteEvent, mainTrade.getRemoteServer());
    }

    /**
     * Cancel the trade and propagate it to remote.
     * @param trade    Trade instance
     * @param playerId Player who canceled it
     */
    public void cancelTrade(@NotNull Trade trade, @NotNull UUID playerId) {
        final UUID tradeId = trade.getTradeId();

        INSTANCE.getProxyEventBus()
                .postToUpstreamAndWaitForResponse(new UpstreamPlayerTradeCancelEvent(tradeId))
                .thenAccept(response -> {
                    if (!response)
                        return;

                    handleTradeCancel(tradeId, playerId);
                    if (trade.isSameServerTrade())
                        return;

                    final RemotePlayerTradeCancelEvent event = new RemotePlayerTradeCancelEvent(playerId, tradeId);
                    INSTANCE.getRemoteEventBus().postToServer(event, trade.getRemoteServer());
                })
                .exceptionally(throwable -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLAYER_TRADE,
                            "Unable to cancel player trade",
                            throwable
                    );
                    return null;
                });
    }

    public void shutdown() {
        this.playerTradeMap.values().forEach(trade -> {
            if (!trade.getInfo().playerServer().equals(INSTANCE.getServerId())) return;

            final PRPlayer prPlayer = INSTANCE.getPlayerManager().get(trade.getInfo().playerId());
            prPlayer.addLostItems(
                    trade.getItems().stream()
                            .map(RemoteItemStack::itemStack)
                            .toList()
            );
        });
    }

    public void givePlayerItems(@NotNull Player player, @NotNull Collection<@NotNull RemoteItemStack> items, long moneyOffer, boolean notify) {
        final PRPlayer prPlayer = this.playerManager.get(player);
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TRADE,
                    "Cannot deliver trade items: player data is not loaded for " + player.getUniqueId()
            );
            return;
        }

        items.forEach(remoteItemStack -> {
            final ItemStack itemStack = remoteItemStack.itemStack();
            if (notify) {
                player.sendMessage(ColorUtils.color(
                        PRMessages.TRADE_SUMMARY_RECEIVED_ENTRY.get(),
                        Placeholder.component("item", ItemStackUtils.getDisplayName(itemStack)
                                .hoverEvent(itemStack)
                        ),
                        Placeholder.parsed("amount", itemStack.getAmount() + "")
                ));
            }

        });

        PlayerItemDelivery.deliver(prPlayer, items.stream()
                .map(RemoteItemStack::itemStack)
                .toList());

        if (moneyOffer > 0)
            player.sendMessage(ColorUtils.color(
                    PRMessages.TRADE_SUMMARY_RECEIVED_MONEY.get(),
                    Placeholder.parsed("amount", moneyOffer + "")
            ));

        PREconomyType.MONEY.deposit(player.getUniqueId(), new EconomyContext(EconomyAction.PLAYER_TRADE), moneyOffer);
    }
}
