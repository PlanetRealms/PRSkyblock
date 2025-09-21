package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionConfirmPurchaseGUI extends ChestGui {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sound = INSTANCE.getSounds();
    private final @NotNull AuctionHouseItem item;
    private final Pattern pattern = new Pattern(
            "111102222"
    );

    private final PatternPane pane = new PatternPane(0, 0, 9, 1, this.pattern);

    public AuctionConfirmPurchaseGUI(@NotNull AuctionHouseItem item) {
        super(1, ComponentHolder.of(ColorUtils.color(AuctionHouseConfig.CONFIRM_PURCHASE_GUI_TITLE.get())));
        this.item = item;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.pane.bindItem(
                '1',
                new GuiItem(AuctionHouseConfig.ACCEPT_PURCHASE.get().clone()
                        .setTagResolvers(
                                Placeholder.parsed("price", this.item.getFormattedPrice())
                        )
                        .build(),
                        event -> {
                            final Player player = (Player) event.getWhoClicked();
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                            ));

                            final PlayerInventory inventory = player.getInventory();
                            final ItemStack itemStack = this.item.getItemStack();
                            if (!InvUtils.canFit(inventory, itemStack)) {
                                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVENTORY_FULL.get()));
                                return;
                            }

                            final UUID sellerId = this.item.getSellerId();
                            if (sellerId.equals(player.getUniqueId())) {
                                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_CANNOT_BUY_OWN.get()));
                                return;
                            }

                            final MLPEconomyType economyType = MLPEconomyType.MONEY;
                            final long price = this.item.getPrice();
                            if (economyType.getBalance(player.getUniqueId()) < price) {
                                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NOT_ENOUGH_MONEY.get()));
                                return;
                            }

                            INSTANCE.getAuctionHouseManager().removeItemAsync(this.item, result -> {
                                if (result) {
                                    final EconomyContext playerContext = new EconomyContext(EconomyAction.AUCTION_HOUSE_PURCHASE);
                                    economyType.withdraw(player.getUniqueId(), playerContext, price);
                                    inventory.addItem(itemStack);
                                    player.sendMessage(ColorUtils.color(
                                            MLPMessages.AUCTION_ITEM_PURCHASED.get(),
                                            Placeholder.parsed("price", this.item.getFormattedPrice()),
                                            Placeholder.parsed("seller", item.getSellerName() == null
                                                    ? "N/A"
                                                    : this.item.getSellerName()
                                            )
                                    ));
                                    this.sound.get("auction-item-purchased").play(player);

                                    final EconomyContext sellerContext = new EconomyContext(EconomyAction.AUCTION_HOUSE_SELL);
                                    economyType.deposit(sellerId, sellerContext, price);
                                    INSTANCE.getAuctionHistoryManager().createHistoryAsync(item, player.getUniqueId());

                                    final Component message = ColorUtils.color(
                                            MLPMessages.AUCTION_ITEM_SOLD.get(),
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
                                                -1,
                                                "auction_item_sold",
                                                Map.of()
                                        );
                                        final PlayerDeferredMessagesManager messagesManager = INSTANCE.getPlayerDeferredMessagesManager();
                                        messagesManager.addValue(this.item.getSellerId(), deferredMessage);
                                        messagesManager.saveAction();
                                    }

                                    return;
                                }

                                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_PURCHASE_FAILED.get()));
                            });
                        }));

        this.pane.bindItem(
                '2',
                new GuiItem(AuctionHouseConfig.CANCEL_PURCHASE.get().build(),
                        event -> {
                            final Player player = (Player) event.getWhoClicked();
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                            ));
                        }));

        this.pane.bindItem('0', new GuiItem(this.item.getItemStack()));

        this.addPane(this.pane);
    }
}
