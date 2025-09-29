package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.component.PagingButtons;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.chat.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.StringUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionHouseGUI extends ChestGui {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();
    private final PaginatedPane itemsPane = new PaginatedPane(0, 0, 9, 5, Pane.Priority.LOW);
    private final StaticPane optionsPane = new StaticPane(0, 5, 9, 1);

    private final @NotNull MLPPlayer player;
    private final @Nullable String searchTerm;

    public AuctionHouseGUI(@NotNull MLPPlayer player, @Nullable String searchTerm) {
        super(6, ComponentHolder.of(ColorUtils.color(AuctionHouseConfig.AUCTION_HOUSE_GUI_TITLE.get())));
        this.player = player;
        this.searchTerm = searchTerm;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));
        final List<GuiItem> items = new ArrayList<>();

        final List<AuctionHouseItem> auctionItems = this.auctionHouseManager.getValues();
        auctionItems.sort(Collections.reverseOrder(Comparator.comparingLong(AuctionHouseItem::getExpireTimestamp)));

        for (AuctionHouseItem item : auctionItems) {
            final String itemName = ColorUtils.stripColor(item.getItemStack().displayName());
            if (this.searchTerm == null || StringUtils.containsIgnoreCase(itemName, this.searchTerm))
                items.add(this.getItemButton(item));
        }

        this.itemsPane.populateWithGuiItems(items);
        this.addPane(this.itemsPane);

        this.optionsPane.addItem(new GuiItem(
                AuctionHouseConfig.MY_AUCTIONS_ITEM.get().build(),
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new MyAuctionItemsGUI(this.player).show(event.getWhoClicked())
                ))
        ), 0, 0);
        this.optionsPane.addItem(new GuiItem(
                AuctionHouseConfig.COLLECTION_BIN_ITEM.get().clone().setTagResolvers(
                        Placeholder.parsed("items", this.player.getExpiredAuctionItems().size() + "")
                ).build(),
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new AuctionCollectionBinGUI(this.player).show(event.getWhoClicked())
                ))
        ), 1, 0);
        this.optionsPane.addItem(new GuiItem(
                AuctionHouseConfig.REFRESH_ITEM.get().build(),
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new AuctionHouseGUI(this.player, this.searchTerm).show(event.getWhoClicked())
                ))
        ), 4, 0);
        this.optionsPane.addItem(new GuiItem(
                AuctionHouseConfig.FILTER_ITEM.get().clone()
                        .setTagResolvers(
                                Placeholder.parsed("filter", this.searchTerm == null
                                        ? "None"
                                        : this.searchTerm)
                        )
                        .build(),
                event -> {
                    final Player clicker = (Player) event.getWhoClicked();
                    clicker.sendMessage(ColorUtils.color(MLPMessages.AUCTION_TYPE_FILTER.get()));
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));
                    new ChatCallback<>(clicker, ChatCallback.Parser.STRING)
                            .onSuccess(text -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new AuctionHouseGUI(this.player, text).show(clicker)
                            )));
                }), 7, 0);
        this.optionsPane.addItem(new GuiItem(
                AuctionHouseConfig.HISTORY_ITEM.get().build(),
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        new AuctionHistoryGUI(this.player, null).show(event.getWhoClicked())
                ))
        ), 6, 0);
        this.optionsPane.addItem(new GuiItem(AuctionHouseConfig.INFO_ITEM.get().build()), 8, 0);

        this.addPane(this.optionsPane);

        final PagingButtons pagingButtons = new PagingButtons(Slot.fromXY(3, 5), 3, this.itemsPane);
        pagingButtons.setBackwardButton(new GuiItem(AuctionHouseConfig.PREVIOUS_PAGE.get().build()));
        pagingButtons.setForwardButton(new GuiItem(AuctionHouseConfig.NEXT_PAGE.get().build()));
        pagingButtons.setPriority(Pane.Priority.HIGH);

        this.addPane(pagingButtons);
    }

    private GuiItem getItemButton(AuctionHouseItem item) {
        final List<Component> lore = ColorUtils.color(
                AuctionHouseConfig.AUCTION_BUY_LORE.get(),
                Placeholder.parsed("price", item.getFormattedPrice()),
                Placeholder.parsed("seller", item.getSellerName() == null ? "N/A" : item.getSellerName()),
                Placeholder.parsed("expiry", item.getFormattedTimeRemaining())
        );

        return new GuiItem(new ItemBuilder(item.getItemStack())
                .appendLore(lore)
                .build(),
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    final UUID sellerId = item.getSellerId();
                    if (sellerId.equals(player.getUniqueId())) {
                        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_CANNOT_BUY_OWN.get()));
                        return;
                    }

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new AuctionConfirmPurchaseGUI(item).show(player)
                    ));
                });
    }
}
