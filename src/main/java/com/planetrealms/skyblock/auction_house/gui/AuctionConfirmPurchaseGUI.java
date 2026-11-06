package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessage;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AuctionConfirmPurchaseGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRSounds sound = INSTANCE.getSounds();

    private final StaticPane staticPane;
    private final @NotNull AuctionHouseItem item;

    public AuctionConfirmPurchaseGUI(@NotNull AuctionHouseItem item) {
        super("auction_confirm_purchase");
        this.item = item;
        this.staticPane = new StaticPane(9, this.getRows());
        this.initialize();
    }

    @Override
    protected void fill() {
        this.setButton(
                this.staticPane,
                "accept",
                new TagResolver[]{
                        Placeholder.parsed("price", this.item.getFormattedPrice())
                },
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    final PlayerInventory inventory = player.getInventory();
                    final ItemStack itemStack = this.item.getItemStack();
                    if (!InvUtils.canFit(inventory, itemStack)) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }

                    final UUID sellerId = this.item.getSellerId();

                    final PREconomyType economyType = PREconomyType.MONEY;
                    final long price = this.item.getPrice();
                    if (economyType.getBalance(player.getUniqueId()) < price) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_NOT_ENOUGH_MONEY.get()));
                        return;
                    }

                    final PRPlayer buyer = INSTANCE.getPlayerManager().get(player);
                    if (buyer == null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                player,
                                "Player data unavailable while purchasing auction item"
                        );
                        return;
                    }

                    INSTANCE.getAuctionHouseManager().purchaseItem(this.item, player.getUniqueId()).thenAccept(result -> {
                        if (result) {
                            final EconomyContext playerContext = new EconomyContext(EconomyAction.AUCTION_HOUSE_PURCHASE);
                            economyType.withdraw(player.getUniqueId(), playerContext, price);
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                                    PlayerItemDelivery.deliver(buyer, List.of(itemStack))
                            ));
                            player.sendMessage(ColorUtils.color(
                                    PRMessages.AUCTION_ITEM_PURCHASED.get(),
                                    Placeholder.parsed("price", this.item.getFormattedPrice()),
                                    Placeholder.parsed("seller", item.getSellerName())
                            ));
                            this.sound.get("auction-item-purchased").play(player);

                            final EconomyContext sellerContext = new EconomyContext(EconomyAction.AUCTION_HOUSE_SELL);
                            economyType.deposit(sellerId, sellerContext, price);

                            final Component message = ColorUtils.color(
                                    PRMessages.AUCTION_ITEM_SOLD.get(),
                                    Placeholder.parsed("player", player.getName()),
                                    Placeholder.parsed("price", this.item.getFormattedPrice())
                            );
                            final String sound = "auction-item-sold";
                            final Player seller = Bukkit.getPlayer(this.item.getSellerId());

                            if (seller != null) {
                                seller.sendMessage(message);
                                this.sound.get(sound).play(seller);
                                return;
                            }

                            final RemotePlayerData data = INSTANCE.getPlayerManager().getRemotePlayerData(sellerId);
                            if (data == null) {
                                final DeferredMessage deferredMessage = new DeferredMessage(
                                        new ObjectId(),
                                        this.item.getSellerId(),
                                        MiniMessage.miniMessage().serialize(message),
                                        sound,
                                        null,
                                        "auction_item_sold",
                                        Map.of()
                                );
                                final PlayerDeferredMessagesManager messagesManager = INSTANCE.getPlayerDeferredMessagesManager();
                                messagesManager.addValue(this.item.getSellerId(), deferredMessage, true);
                            }

                            return;
                        }

                        AuctionActionUnavailableHandler.handle(player);
                    }).exceptionally(error -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.AUCTION_HOUSE,
                                player,
                                "Failed to purchase auction " + this.item.getAuctionId()
                                        + " for player " + player.getUniqueId() + ": " + error
                        );
                        return null;
                    });
                }
        );

        this.setButton(
                this.staticPane,
                "cancel",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sound.get("auction-house-click").play(player);
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));
                }
        );

        final GuiItem display = new GuiItem(this.item.getItemStack());
        final Set<Integer> slots = this.items.get("item").slots();
        for (int slot : slots)
            this.staticPane.addItem(display, Slot.fromIndex(slot));

        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
