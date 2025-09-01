package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.component.PagingButtons;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionCollectionBinGUI extends ChestGui {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PaginatedPane itemsPane = new PaginatedPane(0, 0, 9, 5, Pane.Priority.LOW);
    private final StaticPane optionsPane = new StaticPane(0, 5, 9, 1);

    private final @NotNull MLPPlayer player;

    public AuctionCollectionBinGUI(@NotNull MLPPlayer player) {
        super(6, ComponentHolder.of(ColorUtils.color(AuctionHouseConfig.COLLECTION_BIN_GUI_TITLE.getValue())));
        this.player = player;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));
        final List<GuiItem> items = new ArrayList<>();
        for (AuctionHouseItem item : this.player.getExpiredItems())
            items.add(this.getItemButton(item));

        this.itemsPane.populateWithGuiItems(items);
        this.addPane(this.itemsPane);

        this.optionsPane.addItem(new GuiItem(
                AuctionHouseConfig.RETURN_ITEM.build(),
                event -> this.taskScheduler.schedule(Tasks.sync(
                        INSTANCE,
                        ctx -> new AuctionHouseGUI(this.player, null)
                                .show(event.getWhoClicked())
                ))
        ), 0, 0);
        this.optionsPane.addItem(this.getClaimAllButton(), 4, 0);
        this.optionsPane.addItem(new GuiItem(AuctionHouseConfig.INFO_ITEM.build()), 8, 0);
        this.addPane(this.optionsPane);


        final PagingButtons pagingButtons = new PagingButtons(Slot.fromXY(3, 5), 3, this.itemsPane);
        pagingButtons.setBackwardButton(new GuiItem(AuctionHouseConfig.PREVIOUS_PAGE.build()));
        pagingButtons.setForwardButton(new GuiItem(AuctionHouseConfig.NEXT_PAGE.build()));
        pagingButtons.setPriority(Pane.Priority.HIGH);

        this.addPane(pagingButtons);
    }

    private GuiItem getItemButton(AuctionHouseItem item) {
        final List<Component> lore = ColorUtils.color(AuctionHouseConfig.AUCTION_CLAIM_LORE.getValue());

        return new GuiItem(new ItemBuilder(item.getItemStack())
                .appendLore(lore).build(), event -> {
            final Player player = (Player) event.getWhoClicked();
            final PlayerInventory inventory = player.getInventory();
            final ItemStack itemStack = item.getItemStack();
            if (!InvUtils.canFit(inventory, itemStack)) {
                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVENTORY_FULL.getValue()));
                return;
            }

            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)));
            this.player.removeExpiredItem(item);
            inventory.addItem(itemStack);
            player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_ITEM_CLAIMED.getValue()));
        });
    }

    private GuiItem getClaimAllButton() {
        return new GuiItem(AuctionHouseConfig.CLAIM_ALL_ITEM.build(), event -> {
            final Player player = (Player) event.getWhoClicked();

            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)));
            final List<AuctionHouseItem> items = this.player.getExpiredItems();
            if (items.isEmpty()) {
                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NO_ITEMS_TO_CLAIM.getValue()));
                return;
            }

            if (items.size() > this.getEmptySlots(player)) {
                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVENTORY_FULL.getValue()));
                return;
            }

            for (AuctionHouseItem item : items)
                player.getInventory().addItem(item.getItemStack());

            this.player.clearExpiredItems();
        });
    }

    private int getEmptySlots(Player player) {
        int contents = 0;
        final PlayerInventory inventory = player.getInventory();

        for (int i = 0; i <= inventory.getSize(); i++)
            if (inventory.getItem(i) == null)
                contents++;

        return contents;
    }
}
