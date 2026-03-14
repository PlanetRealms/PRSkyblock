package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryManager;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionHistoryGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHistoryManager historyManager = INSTANCE.getAuctionHistoryManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private final @NotNull MLPPlayer player;
    private final @Nullable String searchTerm;

    public AuctionHistoryGUI(@NotNull MLPPlayer player, @Nullable String searchTerm) {
        super("auction_history");
        this.player = player;
        this.searchTerm = searchTerm;

        this.itemsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.LOW);
        this.optionsPane = new StaticPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("search_term",
                searchTerm == null ?
                        AuctionHouseConfig.NO_SEARCH_FILTER_PLACEHOLDER.get() :
                        searchTerm
        ));

        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();

        final List<AuctionHistoryItem> historyItems = this.historyManager.getValues();
        historyItems.sort(Collections.reverseOrder(Comparator.comparingLong(AuctionHistoryItem::getSoldTimestamp)));

        for (AuctionHistoryItem item : historyItems) {
            final String itemName = ColorUtils.stripColor(item.getItemStack().displayName());
            if (this.searchTerm == null || StringUtils.containsIgnoreCase(itemName, this.searchTerm))
                items.add(this.getItemButton(item));
        }

        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.addPane(Slot.fromIndex(0), this.itemsPane);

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
                    clicker.sendMessage(ColorUtils.color(MLPMessages.AUCTION_TYPE_FILTER.get()));
                    this.sounds.get("auction-house-click").play(clicker);
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    new ChatCallback<>(ChatCallback.Parser.STRING, clicker)
                            .onCancel(() -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new AuctionHistoryGUI(this.player, this.searchTerm).show(clicker)
                            )))
                            .onSuccess(text -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    new AuctionHistoryGUI(this.player, text).show(clicker)
                            )))
                            .display();
                }
        );

        this.setButton(
                this.optionsPane,
                "return",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    new AuctionHouseGUI(this.player, null).show(player);
                }))
        );

        this.setButton(
                this.optionsPane,
                "info",
                new TagResolver[0],
                event -> {}
        );

        this.drawPageButtons(this.itemsPane, this.optionsPane);
        this.addPane(Slot.fromIndex(0), this.optionsPane);
    }

    private GuiItem getItemButton(AuctionHistoryItem item) {
        final List<Component> lore = ColorUtils.color(
                AuctionHouseConfig.AUCTION_HISTORY_LORE.get(),
                Placeholder.parsed("price", item.getFormattedPrice()),
                Placeholder.parsed("seller", item.getSellerName()),
                Placeholder.parsed("buyer", item.getBuyerName()),
                Placeholder.parsed("time", item.getTimeSoldString()));

        return new GuiItem(new ItemBuilder(item.getItemStack()).appendLore(lore).build());
    }
}
