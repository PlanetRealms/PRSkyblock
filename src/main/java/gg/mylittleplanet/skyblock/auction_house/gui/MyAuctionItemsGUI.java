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
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingRemoveEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.gui.pane.PaginatedMaskPane;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MyAuctionItemsGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private final @NotNull MLPPlayer player;

    public MyAuctionItemsGUI(@NotNull MLPPlayer player) {
        super("my_auction_items");
        this.player = player;
        this.itemsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.LOW);
        this.optionsPane = new StaticPane(9, this.getRows());

        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();

        final List<AuctionHouseItem> auctionItems = this.auctionHouseManager.getValues();
        auctionItems.sort(Collections.reverseOrder(Comparator.comparingLong(AuctionHouseItem::getExpireTimestamp)));

        for (AuctionHouseItem item : auctionItems)
            if (item.getSellerId().equals(this.player.getPlayerId()))
                items.add(this.getItemButton(item));

        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.addPane(Slot.fromIndex(0), this.itemsPane);

        this.setButton(
                this.optionsPane,
                "return",
                new TagResolver[0],
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    new AuctionHouseGUI(this.player, null).show(event.getWhoClicked());
                }))
        );

        this.setButton(
                this.optionsPane,
                "info",
                new TagResolver[0],
                event -> {
                }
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

        this.drawPageButtons(this.itemsPane, this.optionsPane);
        this.addPane(Slot.fromIndex(0), this.optionsPane);
    }

    private GuiItem getItemButton(AuctionHouseItem item) {
        final List<Component> lore = ColorUtils.color(AuctionHouseConfig.AUCTION_CANCEL_LORE.get(),
                Placeholder.parsed("price", item.getFormattedPrice()),
                Placeholder.parsed("expiry", item.getFormattedTimeRemaining()));

        return new GuiItem(new ItemBuilder(item.getItemStack())
                .appendLore(lore)
                .build(),
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    if (!InvUtils.canFit(player.getInventory(), item.getItemStack())) {
                        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }

                    this.auctionHouseManager.removeItemAsync(item, result -> {
                        if (result) {
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                            ));
                            player.getInventory().addItem(item.getItemStack());
                            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_ITEM_CLAIMED.get()));
                            INSTANCE.getRemoteEventBus().post(new RemoteAuctionListingRemoveEvent(item));
                            return;
                        }

                        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_CLAIM_FAILED.get()));
                    });
                });
    }
}
