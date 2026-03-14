package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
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
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionCollectionBinGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final @NotNull MLPPlayer player;

    public AuctionCollectionBinGUI(@NotNull MLPPlayer player) {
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
                        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_NO_ITEMS_TO_CLAIM.get()));
                        return;
                    }

                    final List<ItemStack> itemStacks = expiredItems.stream()
                            .map(AuctionHouseItem::getItemStack)
                            .toList();
                    if (!InvUtils.canFit(player.getInventory(), itemStacks)) {
                        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }
                    itemStacks.forEach(stack -> player.getInventory().addItem(stack));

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
                        player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)));
                    this.player.removeExpiredItem(item);
                    inventory.addItem(itemStack);
                    player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_ITEM_CLAIMED.get()));
                });
    }
}
