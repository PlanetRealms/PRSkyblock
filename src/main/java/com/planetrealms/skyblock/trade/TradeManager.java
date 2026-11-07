package com.planetrealms.skyblock.trade;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.communication.trade.PlayerTradeCancelRequest;
import com.planetrealms.protocol.communication.trade.PlayerTradeMutationRequest;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.trade.ProtocolTradeItem;
import com.planetrealms.protocol.trade.ProtocolTradeSnapshot;
import com.planetrealms.protocol.trade.TradeMutation;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.trade.remote.RemoteItemStack;
import com.planetrealms.skyblock.trade.gui.PlayerTradeGUI;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import lombok.Getter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Backend view of proxy-owned sessions. Only this backend holds physical item
 * and money escrow for its own players; the proxy owns offers and acceptance.
 */
@NotNullByDefault
public class TradeManager extends DataMapManager<UUID, Trade> {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Getter
    private final Map<UUID, PlayerTrade> playerTradeMap = new HashMap<>();
    private final Map<UUID, Escrow> escrows = new HashMap<>();
    private final Map<UUID, Set<UUID>> settledPlayers = new HashMap<>();

    private static final class Escrow {
        private final Map<UUID, ItemStack> items = new LinkedHashMap<>();
        private long money;
    }

    public boolean isTradeActive(UUID playerId) {
        return this.playerTradeMap.containsKey(playerId);
    }

    public @Nullable PlayerTrade getTradeInstance(Player player) {
        return this.playerTradeMap.get(player.getUniqueId());
    }

    public Collection<PlayerTrade> getTradeInstances() {
        return this.playerTradeMap.values();
    }

    public void addTradeInstance(PlayerTrade trade) {
        this.playerTradeMap.put(trade.getInfo().playerId(), trade);
    }

    /**
     * Opens the local participants' trade inventories. Both locally initiated
     * and forwarded accepted trades share this UI setup.
     * Must run on the Bukkit main thread.
     */
    public void openTradeInventories(Trade trade) {
        for (Map.Entry<UUID, PlayerTrade> entry : trade.getTradeInstances().entrySet()) {
            final Player player = Bukkit.getPlayer(entry.getKey());
            if (player == null)
                continue;

            final PlayerTradeGUI inventory = new PlayerTradeGUI(player, entry.getValue());
            entry.getValue().setTradeInventory(inventory);
            inventory.show(player);
        }
    }

    /**
     * Registers an accepted trade received from another backend.
     * Must run on the Bukkit main thread.
     */
    public boolean acceptRemoteTrade(Trade trade) {
        final boolean hasLocalParticipant = trade.getTradeInstances().values().stream()
                .anyMatch(participant -> participant.getInfo().playerServer().equals(INSTANCE.getServerId())
                        && Bukkit.getPlayer(participant.getInfo().playerId()) != null
                        && !this.isTradeActive(participant.getInfo().playerId()));
        if (!hasLocalParticipant || !this.add(trade.getTradeId(), trade))
            return false;

        this.openTradeInventories(trade);
        return true;
    }

    @Override
    public boolean add(UUID key, Trade value) {
        final boolean added = super.add(key, value);
        if (added)
            value.getTradeInstances().values().forEach(this::addTradeInstance);
        return added;
    }

    @Override
    public boolean remove(UUID key) {
        final Trade trade = this.getAndRemove(key);
        if (trade == null)
            return false;

        trade.getTradeInstances().values().forEach(info ->
                this.playerTradeMap.remove(info.getInfo().playerId()));
        return true;
    }

    public void applySnapshot(ProtocolTradeSnapshot snapshot) {
        final Trade trade = this.get(snapshot.tradeId());
        if (trade == null || trade.isCompleted() || snapshot.revision() < trade.getRevision())
            return;

        for (var offer : snapshot.offers()) {
            final PlayerTrade participant = trade.getPlayerInstance(offer.playerId());
            if (participant == null)
                continue;

            participant.getItems().clear();
            for (ProtocolTradeItem item : offer.items()) {
                final ItemStack stack = ItemStackUtils.fromNBTString(item.itemNbt());
                if (stack == null) {
                    DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TRADE,
                        "Invalid item NBT in trade " + trade.getTradeId() + " for item " + item.itemId()
                    );
                    continue;
                }
                participant.getItems().add(new RemoteItemStack(item.itemId(), stack));
            }
            participant.setMoneyOffer(offer.money());
            participant.setAccepted(offer.accepted());
        }

        trade.setRevision(snapshot.revision());
        trade.redraw();
    }

    private CompletableFuture<Boolean> mutate(Trade trade, UUID playerId, TradeMutation mutation,
                                               @Nullable ProtocolTradeItem item, @Nullable UUID itemId,
                                               long money, boolean accepted) {
        final var request = new PlayerTradeMutationRequest(trade.getTradeId(), playerId, mutation,
                item, itemId, money, accepted, trade.getRevision());
        return requestExecutor.requestProxy(request)
                .thenApply(snapshot -> {
                    if (snapshot == null)
                        return false;
                    taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> this.applySnapshot(snapshot)));
                    return snapshot.accepted();
                }).exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TRADE,
                        "Failed to update proxy-owned trade " + trade.getTradeId(),
                        ex
                    );
                    return false;
                });
    }

    /** Called after the GUI has reserved the item from the player's inventory. */
    public CompletableFuture<Boolean> addLocalItem(Trade trade, UUID playerId, RemoteItemStack item) {
        final Escrow escrow = this.escrows.computeIfAbsent(playerId, _ -> new Escrow());
        escrow.items.put(item.uniqueId(), item.itemStack().clone());
        trade.getPlayerInstance(playerId).getItems().add(item);
        trade.redraw();

        return this.mutate(trade, playerId, TradeMutation.ADD_ITEM,
                new ProtocolTradeItem(item.uniqueId(), ItemStackUtils.toNBTString(item.itemStack())),
                null, 0, false).thenApply(success -> {
            if (!success)
                taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                        this.refundEscrowItem(playerId, item.uniqueId())));
            return success;
        });
    }

    public CompletableFuture<Boolean> removeLocalItem(Trade trade, UUID playerId, RemoteItemStack item) {
        return this.mutate(trade, playerId, TradeMutation.REMOVE_ITEM, null,
                item.uniqueId(), 0, false).thenApply(success -> {
            if (success)
                taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                        this.refundEscrowItem(playerId, item.uniqueId())));
            return success;
        });
    }

    /** Changes the locally reserved balance only after a successful balance check. */
    public CompletableFuture<Boolean> changeMoneyOffer(Trade trade, UUID playerId, long moneyOffer) {
        final Escrow escrow = this.escrows.computeIfAbsent(playerId, _ -> new Escrow());
        final long previous = escrow.money;
        if (moneyOffer < 0 || (moneyOffer > previous &&
                PREconomyType.MONEY.getBalance(playerId) < moneyOffer - previous))
            return CompletableFuture.completedFuture(false);

        this.moveEscrowMoney(playerId, previous, moneyOffer);
        escrow.money = moneyOffer;
        return this.mutate(trade, playerId, TradeMutation.SET_MONEY, null, null, moneyOffer, false)
                .thenApply(success -> {
                    if (!success)
                        taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                            if (this.escrows.get(playerId) == escrow) {
                                this.moveEscrowMoney(playerId, escrow.money, previous);
                                escrow.money = previous;
                            }
                        }));
                    return success;
                });
    }

    private void moveEscrowMoney(UUID playerId, long before, long after) {
        final EconomyContext context = new EconomyContext(EconomyAction.PLAYER_TRADE);
        if (after > before)
            PREconomyType.MONEY.withdraw(playerId, context, after - before);
        else if (after < before)
            PREconomyType.MONEY.deposit(playerId, context, before - after);
    }

    public CompletableFuture<Boolean> communicateTradeAccepted(PlayerTrade trade) {
        final Trade session = this.get(trade.getParentTradeId());
        if (session == null || session.isCompleted())
            return CompletableFuture.completedFuture(false);
        return this.mutate(session, trade.getInfo().playerId(), TradeMutation.SET_ACCEPT,
                null, null, 0, !trade.isAccepted());
    }

    public CompletableFuture<Boolean> cancelTrade(Trade trade, UUID playerId) {
        return requestExecutor.requestProxy(
                        new PlayerTradeCancelRequest(trade.getTradeId(), playerId))
                .thenApply(Boolean.TRUE::equals)
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                        DebugSourceImpl.PLAYER_TRADE,
                        "Failed to cancel trade " + trade.getTradeId(),
                        ex
                    );
                    return false;
                });
    }

    /**
     * Validate the frozen proxy offer against assets held by the local backend.
     * A proxy snapshot alone must never authorize an item or currency payout.
     * Called on the Bukkit main thread by the prepare RPC listener.
     */
    public boolean verifyEscrow(UUID tradeId, UUID playerId, ProtocolTradeSnapshot snapshot) {
        final Trade trade = this.get(tradeId);
        if (trade == null || trade.isCompleted() || !snapshot.accepted()
                || !tradeId.equals(snapshot.tradeId()) || snapshot.revision() < trade.getRevision()
                || snapshot.offers().size() != 2
                || snapshot.offers().stream().anyMatch(offer -> !offer.accepted()))
            return false;

        final PlayerTrade participant = trade.getPlayerInstance(playerId);
        if (participant == null || !participant.getInfo().playerServer().equals(INSTANCE.getServerId()))
            return false;

        final var offers = snapshot.offers().stream()
                .filter(offer -> offer.playerId().equals(playerId))
                .toList();
        if (offers.size() != 1)
            return false;

        final var offer = offers.getFirst();
        final Escrow escrow = this.escrows.get(playerId);
        if (escrow == null)
            return offer.money() == 0 && offer.items().isEmpty();

        if (escrow.money != offer.money() || escrow.items.size() != offer.items().size())
            return false;

        for (ProtocolTradeItem item : offer.items()) {
            final ItemStack stack = escrow.items.get(item.itemId());
            if (stack == null || !ItemStackUtils.toNBTString(stack).equals(item.itemNbt()))
                return false;
        }

        return true;
    }

    /** Each backend releases escrow exclusively for its own player. */
    public void finishCancelled(UUID tradeId) {
        final Trade trade = this.get(tradeId);
        if (trade == null || trade.isCompleted())
            return;

        trade.setCompleted(true);
        for (PlayerTrade participant : trade.getTradeInstances().values()) {
            if (!participant.getInfo().playerServer().equals(INSTANCE.getServerId()))
                continue;
            final UUID playerId = participant.getInfo().playerId();
            final Escrow escrow = this.escrows.remove(playerId);
            if (escrow != null) {
                for (Map.Entry<UUID, ItemStack> item : escrow.items.entrySet())
                    this.deliverItem(playerId, item.getValue());
                this.moveEscrowMoney(playerId, escrow.money, 0);
            }
            final Player player = Bukkit.getPlayer(playerId);
            if (player != null)
                player.closeInventory();
        }
        this.remove(tradeId);
    }

    /** Each participant must be paid once, including when both are on this same server. */
    public boolean beginSettlement(UUID tradeId, UUID playerId) {
        return this.settledPlayers.computeIfAbsent(tradeId, _ -> new HashSet<>()).add(playerId);
    }

    public void finishSuccessful(UUID tradeId, UUID playerId) {
        final Trade trade = this.get(tradeId);
        if (trade == null)
            return;
        this.escrows.remove(playerId);
        final Set<UUID> paid = this.settledPlayers.get(tradeId);
        if (paid != null && trade.getTradeInstances().values().stream()
                .filter(participant -> participant.getInfo().playerServer().equals(INSTANCE.getServerId()))
                .allMatch(participant -> paid.contains(participant.getInfo().playerId()))) {
            taskScheduler.schedule(Tasks.later(INSTANCE, 3L, _ -> {
                this.remove(tradeId);
                this.settledPlayers.remove(tradeId);
            }));
        }
    }

    private void refundEscrowItem(UUID playerId, UUID itemId) {
        final Escrow escrow = this.escrows.get(playerId);
        if (escrow == null)
            return;
        final ItemStack item = escrow.items.remove(itemId);
        if (item != null)
            this.deliverItem(playerId, item);
    }

    private void deliverItem(UUID playerId, ItemStack item) {
        final PRPlayer cached = this.playerManager.getFromCache(playerId);
        if (cached != null) {
            PlayerItemDelivery.deliver(cached, List.of(item));
            return;
        }

        final Player player = Bukkit.getPlayer(playerId);
        if (player == null) {
            this.storeUndeliveredItems(playerId, List.of(item.clone()));
            return;
        }

        final Collection<ItemStack> leftovers = player.getInventory().addItem(item.clone()).values();
        if (!leftovers.isEmpty())
            this.storeUndeliveredItems(playerId, leftovers);
    }

    /** A participant may have disconnected before the proxy's cancellation/settlement event arrives. */
    private void storeUndeliveredItems(UUID playerId, Collection<ItemStack> items) {
        final List<ItemStack> copies = items.stream().map(ItemStack::clone).toList();
        final PRPlayer cached = this.playerManager.getFromCache(playerId);
        if (cached != null) {
            PlayerItemDelivery.storeLostItems(cached, copies);
            return;
        }

        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final PRPlayer offline = this.playerManager.get(playerId, false);
            if (offline == null) {
                DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TRADE,
                    "Could not load offline player " + playerId + " to return reserved trade items"
                );
                return;
            }

            PlayerItemDelivery.storeLostItems(offline, copies);
            if (!this.playerManager.saveValue(offline))
                DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_TRADE,
                    "Failed to persist returned trade items for offline player " + playerId
                );
        }));
    }

    public void shutdown() {
        for (Trade trade : new ArrayList<>(this.getValues()))
            this.finishCancelled(trade.getTradeId());
    }

    public void givePlayerItems(UUID playerId, Collection<RemoteItemStack> items, long moneyOffer) {
        for (RemoteItemStack item : items)
            this.deliverItem(playerId, item.itemStack());
        if (moneyOffer > 0)
            PREconomyType.MONEY.deposit(playerId,
                    new EconomyContext(EconomyAction.PLAYER_TRADE), moneyOffer);
    }

    public void givePlayerItems(Player player, Collection<RemoteItemStack> items, long moneyOffer, boolean notify) {
        items.forEach(remoteItemStack -> {
            final ItemStack itemStack = remoteItemStack.itemStack();
            if (notify)
                player.sendMessage(ColorUtils.color(
                        PRMessages.TRADE_SUMMARY_RECEIVED_ENTRY.get(),
                        Placeholder.component("item", ItemStackUtils.getDisplayName(itemStack).hoverEvent(itemStack)),
                        Placeholder.parsed("amount", String.valueOf(itemStack.getAmount()))
                ));

            this.deliverItem(player.getUniqueId(), itemStack);
        });

        if (moneyOffer > 0) {
            if (notify)
                player.sendMessage(ColorUtils.color(
                        PRMessages.TRADE_SUMMARY_RECEIVED_MONEY.get(),
                        Placeholder.parsed("amount", String.valueOf(moneyOffer))
                ));
            PREconomyType.MONEY.deposit(player.getUniqueId(),
                    new EconomyContext(EconomyAction.PLAYER_TRADE), moneyOffer);
        }
    }
}
