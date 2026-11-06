package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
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
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AuctionCollectionBinGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;
    private final PRSounds sounds = INSTANCE.getSounds();

    private final @NotNull PRPlayer player;

    public AuctionCollectionBinGUI(@NotNull PRPlayer player) {
        super("auction_collection_bin");
        this.player = player;
        this.itemsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.LOW);
        this.optionsPane = new StaticPane(9, this.getRows());
        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();
        for (AuctionHouseItem item : this.player.getExpiredAuctionItems())
            items.add(this.getItemButton(item));

        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.addPane(Slot.fromIndex(0), this.itemsPane);

        this.setButton(
                this.optionsPane,
                "return",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                            new AuctionHouseGUI(this.player, null).show(player)
                    ));
                }
        );

        this.setButton(
                this.optionsPane,
                "claim_all",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();

                    this.sounds.get("auction-house-click").play(player);
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)));
                    final Set<AuctionHouseItem> expiredItems = this.player.getExpiredAuctionItems();
                    if (expiredItems.isEmpty()) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_NO_ITEMS_TO_CLAIM.get()));
                        return;
                    }

                    final List<ItemStack> itemStacks = expiredItems.stream()
                            .map(AuctionHouseItem::getItemStack)
                            .toList();
                    if (!InvUtils.canFit(player.getInventory(), itemStacks)) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }
                    PlayerItemDelivery.deliver(this.player, itemStacks);

                    this.player.clearExpiredItems();
                }
        );

        this.setButton(
                this.optionsPane,
                "info",
                new TagResolver[0],
                event -> {
                }
        );

        this.drawPageButtons(this.itemsPane, this.optionsPane);
        this.addPane(Slot.fromIndex(0), this.optionsPane);
    }

    private GuiItem getItemButton(AuctionHouseItem item) {
        final List<Component> lore = ColorUtils.color(
                AuctionHouseConfig.AUCTION_CLAIM_LORE.get(),
                Placeholder.parsed("expiry", item.getFormattedTimeRemaining())
        );

        return new GuiItem(new ItemBuilder(item.getItemStack())
                .appendLore(lore)
                .build(),
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sounds.get("auction-house-click").play(player);

                    final PlayerInventory inventory = player.getInventory();
                    final ItemStack itemStack = item.getItemStack();
                    if (!InvUtils.canFit(inventory, itemStack)) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)));
                    this.player.removeExpiredItem(item);
                    PlayerItemDelivery.deliver(this.player, List.of(itemStack));
                    player.sendMessage(ColorUtils.color(PRMessages.AUCTION_ITEM_CLAIMED.get()));
                });
    }
}
