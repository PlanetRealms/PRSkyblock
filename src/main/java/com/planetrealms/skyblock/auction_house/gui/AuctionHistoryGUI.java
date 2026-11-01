package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.skyblock.auction_house.history.AuctionHistoryItem;
import com.planetrealms.skyblock.auction_house.history.AuctionHistoryManager;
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
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class AuctionHistoryGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHistoryManager historyManager = INSTANCE.getAuctionHistoryManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private final PRPlayer player;
    private @Nullable String searchTerm;

    public AuctionHistoryGUI(PRPlayer player, @Nullable String searchTerm) {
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
            if (this.searchTerm == null || Strings.CI.contains(itemName, this.searchTerm))
                items.add(this.getItemButton(item));
        }

        this.itemsPane.clear();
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
                new TagResolver[]{Placeholder.parsed("current_search", this.searchTerm == null ? "None" : this.searchTerm)},
                event -> {
                    final Player clicker = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(clicker);

                    if (event.isRightClick()) {
                        this.searchTerm = null;
                        if (this.itemsPane.getPages() > 0)
                            this.itemsPane.setPage(0);
                        this.clearResolvers();
                        this.addResolver(Placeholder.parsed(
                                "search_term",
                                AuctionHouseConfig.NO_SEARCH_FILTER_PLACEHOLDER.get()
                        ));
                        this.updateTitle();
                        this.updateDefaults();
                        return;
                    }

                    clicker.sendMessage(ColorUtils.color(PRMessages.AUCTION_TYPE_FILTER.get()));
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                            clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    new ChatCallback<>(ChatCallback.Parser.STRING, clicker)
                            .onCancel(() -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                                    new AuctionHistoryGUI(this.player, this.searchTerm).show(clicker)
                            )))
                            .onSuccess(text -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                                    new AuctionHistoryGUI(this.player, text.isBlank() ? null : text.trim()).show(clicker)
                            )))
                            .display();
                }
        );

        this.setButton(
                this.optionsPane,
                "return",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    new AuctionHouseGUI(this.player, null).show(player);
                }))
        );

        this.setButton(
                this.optionsPane,
                "info",
                new TagResolver[0],
                _ -> {
                }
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
