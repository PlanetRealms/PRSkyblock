package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.gui.pane.PaginatedMaskPane;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.apache.commons.lang.StringUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionHouseGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private final @NotNull MLPPlayer player;
    private final @Nullable String searchTerm;

    public AuctionHouseGUI(@NotNull MLPPlayer player, @Nullable String searchTerm) {
        super("auction_house");
        this.player = player;
        this.searchTerm = searchTerm;
        this.itemsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.LOW);
        this.optionsPane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("search_term",
                searchTerm == null ?
                        AuctionHouseConfig.NO_SEARCH_FILTER_PLACEHOLDER.get() :
                        searchTerm
        ));
        this.addResolver(Placeholder.parsed("items", this.player.getExpiredAuctionItems().size() + ""));

        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();

        final List<AuctionHouseItem> auctionItems = this.auctionHouseManager.getValues();
        auctionItems.sort(Collections.reverseOrder(Comparator.comparingLong(AuctionHouseItem::getExpireTimestamp)));

        for (AuctionHouseItem item : auctionItems) {
            final String itemName = ColorUtils.stripColor(item.getItemStack().displayName());
            if (this.searchTerm == null || StringUtils.containsIgnoreCase(itemName, this.searchTerm))
                items.add(this.getItemButton(item));
        }

        this.itemsPane.clear();
        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.addPane(Slot.fromIndex(0), this.itemsPane);

        this.setButton(
                this.optionsPane,
                "my_auctions",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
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
                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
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
                new TagResolver[0],
                event -> {
                    final Player clicker = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(clicker);
                    clicker.sendMessage(ColorUtils.color(MLPMessages.AUCTION_TYPE_FILTER.get()));
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    new ChatCallback<>(ChatCallback.Parser.STRING, clicker)
                            .onCancel(() -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new AuctionHouseGUI(this.player, this.searchTerm).show(clicker)
                            )))
                            .onSuccess(text -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new AuctionHouseGUI(this.player, text).show(clicker)
                            )))
                            .display();
                }
        );

        this.setButton(
                this.optionsPane,
                "history",
                new TagResolver[0],
                event ->
                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                            final Player player = (Player) event.getWhoClicked();
                            this.sounds.get("auction-house-click").play(player);
                            new AuctionHistoryGUI(this.player, null).show(event.getWhoClicked());
                        }))
        );

        this.setButton(
                this.optionsPane,
                "info",
                new TagResolver[0],
                event -> {}
        );

        this.addPane(Slot.fromIndex(0), this.optionsPane);


        this.drawPageButtons(this.itemsPane, this.optionsPane);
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

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new AuctionConfirmPurchaseGUI(item).show(player)
                    ));
                });
    }
}
