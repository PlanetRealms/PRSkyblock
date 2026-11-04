package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.AuctionHouseCache;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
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
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AuctionCollectionBinGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;
    private final PRSounds sounds = INSTANCE.getSounds();
    private final AuctionHouseCache auctionHouseManager = INSTANCE.getAuctionHouseManager();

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
        for (AuctionHouseItem item : this.getAllExpiredItems())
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
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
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
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)));
                    final List<AuctionHouseItem> expiredItems = this.getAllExpiredItems();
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

                    this.claimItems(player, expiredItems, false);
                }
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

    private @NotNull List<AuctionHouseItem> getAllExpiredItems() {
        final Map<UUID, AuctionHouseItem> items = new LinkedHashMap<>();
        for (AuctionHouseItem item : this.player.getExpiredAuctionItems())
            items.put(item.getAuctionId(), item);
        for (AuctionHouseItem item : this.auctionHouseManager.getExpiredItems(this.player.getPlayerId()))
            items.put(item.getAuctionId(), item);
        return List.copyOf(items.values());
    }

    /**
     * A single upstream claim request for all proxy-owned expired auctions.
     * Legacy PRPlayer collection-bin items remain local.
     */
    private void claimItems(@NotNull Player player, @NotNull List<AuctionHouseItem> items, boolean notifySuccess) {
        final Map<UUID, AuctionHouseItem> proxyItems = new LinkedHashMap<>();
        final List<AuctionHouseItem> legacyItems = new ArrayList<>();
        final List<UUID> unavailableIds = new ArrayList<>();
        final Set<AuctionHouseItem> legacyBin = this.player.getExpiredAuctionItems();

        for (AuctionHouseItem item : items) {
            if (this.auctionHouseManager.hasExpired(item.getAuctionId()))
                proxyItems.put(item.getAuctionId(), item);
            else if (legacyBin.contains(item))
                legacyItems.add(item);
            else
                unavailableIds.add(item.getAuctionId());
        }

        this.auctionHouseManager.claimExpiredItems(this.player.getPlayerId(), proxyItems.keySet())
                .thenAccept(claimedIds -> {
                    final List<ItemStack> claimedItems = new ArrayList<>();
                    final List<UUID> failedIds = new ArrayList<>(unavailableIds);

                    for (AuctionHouseItem item : legacyItems) {
                        this.player.removeExpiredItem(item);
                        claimedItems.add(item.getItemStack());
                    }

                    for (AuctionHouseItem item : proxyItems.values()) {
                        if (claimedIds.contains(item.getAuctionId())) {
                            // An old player-data claim may reference the same auction after migration.
                            this.player.removeExpiredItem(item);
                            claimedItems.add(item.getItemStack());
                        } else
                            failedIds.add(item.getAuctionId());
                    }

                    this.deliverClaimedItems(player, claimedItems);
                    if (notifySuccess && !claimedItems.isEmpty())
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_ITEM_CLAIMED.get()));

                    if (!failedIds.isEmpty())
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.AUCTION_HOUSE,
                                player,
                                "Failed to claim expired auctions " + failedIds + " for player " + player.getUniqueId()
                        );
                });
    }

    /**
     * If inventory changes while the RPC is in flight, store any leftovers in lost items.
     */
    private void deliverClaimedItems(@NotNull Player player, @NotNull List<ItemStack> items) {
        if (items.isEmpty()) return;

        if (!player.isOnline()) {
            this.player.addLostItems(items);
            return;
        }

        final var leftovers = player.getInventory().addItem(items.toArray(ItemStack[]::new));
        if (!leftovers.isEmpty())
            this.player.addLostItems(leftovers.values());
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

                    final ItemStack itemStack = item.getItemStack();
                    if (!InvUtils.canFit(player.getInventory(), itemStack)) {
                        player.sendMessage(ColorUtils.color(PRMessages.AUCTION_INVENTORY_FULL.get()));
                        return;
                    }

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));
                    this.claimItems(player, List.of(item), true);
                });
    }
}
