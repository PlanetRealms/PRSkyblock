package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.AuctionHouseCache;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.callback.ChatCallback;
import com.planetrealms.toolkit.gui.pane.PaginatedMaskPane;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.apache.commons.lang3.Strings;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class AuctionHouseGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHouseCache auctionHouseManager = INSTANCE.getAuctionHouseManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private final PRPlayer player;
    private @Nullable String searchTerm;
    private AuctionCategory category;
    private AuctionOrder order;

    public AuctionHouseGUI(PRPlayer player, @Nullable String searchTerm) {
        this(player, searchTerm, AuctionCategory.ALL, AuctionOrder.NEWEST);
    }

    private AuctionHouseGUI(PRPlayer player, @Nullable String searchTerm,
                            AuctionCategory category, AuctionOrder order) {
        super("auction_house");
        this.player = player;
        this.searchTerm = searchTerm;
        this.category = category;
        this.order = order;
        this.itemsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.LOW);
        this.optionsPane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("search_term", this.getSearchDisplay()));
        this.addResolver(Placeholder.parsed("items", (this.player.getExpiredAuctionItems().size() + this.auctionHouseManager.getExpiredItems(this.player.getPlayerId()).size()) + ""));

        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();

        final List<AuctionHouseItem> auctionItems = this.auctionHouseManager.getValues().stream()
                .filter(item -> this.category.matches(item.getItemStack().getType()))
                .filter(item -> this.searchTerm == null || Strings.CI.contains(
                        ColorUtils.stripColor(item.getItemStack().displayName()), this.searchTerm))
                .sorted(this.order.comparator())
                .toList();

        for (AuctionHouseItem item : auctionItems)
            items.add(this.getItemButton(item));

        this.itemsPane.clear();
        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.addPane(Slot.fromIndex(0), this.itemsPane);

        this.setButton(
                this.optionsPane,
                "my_auctions",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    new MyAuctionItemsGUI(this.player).show(player);
                }))
        );

        this.setButton(
                this.optionsPane,
                "collection_bin",
                new TagResolver[0],
                event ->
                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                            final Player player = (Player) event.getWhoClicked();
                            this.sounds.get("auction-house-click").play(player);
                            new AuctionCollectionBinGUI(this.player).show(player);
                        }))
        );

        this.setButton(this.optionsPane,
                "refresh",
                new TagResolver[0],
                event -> {
                    this.popupItem(
                            "refreshed",
                            new TagResolver[0],
                            Slot.fromIndex(event.getSlot()),
                            60
                    );

                    this.sounds.get("auction-house-click").play(event.getWhoClicked());
                    this.updateDefaults();
                });

        this.setButton(
                this.optionsPane,
                "filter",
                new TagResolver[]{Placeholder.parsed("current_search", this.searchTerm == null ? "None" : this.searchTerm)},
                event -> {
                    final Player clicker = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(clicker);

                    if (event.isShiftClick() && event.isRightClick()) {
                        this.searchTerm = null;
                        this.category = AuctionCategory.ALL;
                        this.order = AuctionOrder.NEWEST;
                        this.refreshFilters();
                        return;
                    }

                    if (event.isRightClick()) {
                        this.searchTerm = null;
                        this.refreshFilters();
                        return;
                    }

                    clicker.sendMessage(ColorUtils.color(PRMessages.AUCTION_TYPE_FILTER.get()));
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    new ChatCallback<>(ChatCallback.Parser.STRING, clicker)
                            .onCancel(() -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                                    new AuctionHouseGUI(this.player, this.searchTerm, this.category, this.order).show(clicker)
                            )))
                            .onSuccess(text -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                                    new AuctionHouseGUI(this.player,
                                            text.isBlank() ? null : text.trim(),
                                            this.category, this.order).show(clicker)
                            )))
                            .display();
                }
        );

        if (this.items.containsKey("category"))
            this.setButton(
                    this.optionsPane,
                    "category",
                    new TagResolver[]{Placeholder.parsed("selected_category", this.category.getDisplayName())},
                    event -> {
                        this.sounds.get("auction-house-click").play(event.getWhoClicked());
                        if (event.isShiftClick() && event.isRightClick())
                            this.category = AuctionCategory.ALL;
                        else {
                            final AuctionCategory[] values = AuctionCategory.values();
                            final int direction = event.isRightClick() ? -1 : 1;
                            this.category = values[Math.floorMod(this.category.ordinal() + direction, values.length)];
                        }
                        this.refreshFilters();
                    }
            );

        if (this.items.containsKey("sort"))
            this.setButton(
                    this.optionsPane,
                    "sort",
                    new TagResolver[]{Placeholder.parsed("selected_order", this.order.getDisplayName())},
                    event -> {
                        this.sounds.get("auction-house-click").play(event.getWhoClicked());
                        if (event.isShiftClick() && event.isRightClick())
                            this.order = AuctionOrder.NEWEST;
                        else {
                            final AuctionOrder[] values = AuctionOrder.values();
                            final int direction = event.isRightClick() ? -1 : 1;
                            this.order = values[Math.floorMod(this.order.ordinal() + direction, values.length)];
                        }
                        this.refreshFilters();
                    }
            );

        this.setButton(
                this.optionsPane,
                "history",
                new TagResolver[0],
                event ->
                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                            final Player player = (Player) event.getWhoClicked();
                            this.sounds.get("auction-house-click").play(player);
                            new AuctionHistoryGUI(this.player, null).show(event.getWhoClicked());
                        }))
        );

        this.addPane(Slot.fromIndex(0), this.optionsPane);

        this.drawPageButtons(this.itemsPane, this.optionsPane);
    }

    private String getSearchDisplay() {
        return this.searchTerm == null
                ? AuctionHouseConfig.NO_SEARCH_FILTER_PLACEHOLDER.get()
                : this.searchTerm;
    }

    private void refreshFilters() {
        if (this.itemsPane.getPages() > 0)
            this.itemsPane.setPage(0);
        this.clearResolvers();
        this.addResolver(Placeholder.parsed("search_term", this.getSearchDisplay()));
        this.addResolver(Placeholder.parsed("items", (this.player.getExpiredAuctionItems().size() + this.auctionHouseManager.getExpiredItems(this.player.getPlayerId()).size()) + ""));
        this.updateTitle();
        this.updateDefaults();
    }

    private GuiItem getItemButton(AuctionHouseItem item) {
        final List<Component> lore = ColorUtils.color(
                AuctionHouseConfig.AUCTION_BUY_LORE.get(),
                Placeholder.parsed("price", item.getFormattedPrice()),
                Placeholder.parsed("seller", item.getSellerName()),
                Placeholder.parsed("expiry", item.getFormattedTimeRemaining())
        );

        return new GuiItem(new ItemBuilder(item.getItemStack())
                .appendLore(lore)
                .build(),
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    if (!this.auctionHouseManager.has(item.getAuctionId())
                            || item.getExpireTimestamp() <= System.currentTimeMillis()) {
                        AuctionActionUnavailableHandler.handle(player);
                        return;
                    }

                    this.sounds.get("auction-house-click").play(player);

                    final UUID sellerId = item.getSellerId();
                    if (sellerId.equals(player.getUniqueId())) {
                        this.popupItem(
                                "own_listing",
                                new TagResolver[0],
                                Slot.fromIndex(event.getSlot()),
                                60
                        );

                        return;
                    }

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                            new AuctionConfirmPurchaseGUI(item).show(player)
                    ));
                });
    }
}
