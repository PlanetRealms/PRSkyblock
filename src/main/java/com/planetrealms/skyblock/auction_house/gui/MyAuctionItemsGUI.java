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
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.pane.PaginatedMaskPane;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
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

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MyAuctionItemsGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AuctionHouseCache auctionHouseManager = INSTANCE.getAuctionHouseManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private final @NotNull PRPlayer player;

    public MyAuctionItemsGUI(@NotNull PRPlayer player) {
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
                event -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    new AuctionHouseGUI(this.player, null).show(event.getWhoClicked());
                }))
        );

        this.setButton(
                this.optionsPane,
                "info",
                new TagResolver[0],
                _ -> {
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
                    if (!this.auctionHouseManager.has(item.getAuctionId())
                            || item.getExpireTimestamp() <= System.currentTimeMillis()) {
                        AuctionActionUnavailableHandler.handle(player);
                        return;
                    }

                    this.sounds.get("auction-house-click").play(player);
                    if (!InvUtils.canFit(player.getInventory(), item.getItemStack())) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }

                    this.auctionHouseManager.removeItem(item).thenAccept(result -> {
                        if (result) {
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                                PlayerItemDelivery.deliver(this.player, List.of(item.getItemStack()));
                                player.sendMessage(ColorUtils.color(PRMessages.AUCTION_ITEM_CLAIMED.get()));
                            }));
                            return;
                        }

                        AuctionActionUnavailableHandler.handle(player);
                    });
                });
    }
}
