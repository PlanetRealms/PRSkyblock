package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.AuctionHouseCache;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AuctionConfirmListingGUI extends ConfigChestGUI {
    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRSounds sound = INSTANCE.getSounds();
    private final AuctionHouseCache auctionHouseManager = INSTANCE.getAuctionHouseManager();

    private final @NotNull ItemStack item;
    private final long price;

    private final StaticPane staticPane;

    public AuctionConfirmListingGUI(@NotNull ItemStack item, long price) {
        super("auction_confirm_listing");
        this.item = item;
        this.price = price;
        this.staticPane = new StaticPane(9, this.getRows());
        this.initialize();
    }

    @Override
    protected void fill() {
        final ItemStack clone = this.item.clone();
        final String priceFormatted = BALANCE_FORMAT.format(this.price);

        this.setButton(
                this.staticPane,
                "accept",
                new TagResolver[] {
                        Placeholder.parsed("price", priceFormatted)
                },
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.taskScheduler.schedule(Tasks.sync(PRSkyblock.INSTANCE, ctx ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    final AuctionHouseItem auctionHouseItem = new AuctionHouseItem(
                            this.getRandomId(),
                            player.getUniqueId(),
                            this.price,
                            item.clone(),
                            System.currentTimeMillis() + AuctionHouseConfig.EXPIRE_TIME.get()
                    );

                    final ItemStack removedItem = this.item.clone();
                    this.item.setAmount(0);
                    this.auctionHouseManager.addItem(auctionHouseItem).thenAccept(created ->
                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                if (created) {
                                    player.sendMessage(ColorUtils.color(
                                            PRMessages.AUCTION_CREATED.get(),
                                            Placeholder.parsed("price", priceFormatted)
                                    ));
                                    this.sound.get("auction-item-added").play(player);
                                    return;
                                }

                                // The proxy did not persist the listing. Return the reserved item.
                                final var prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
                                if (prPlayer != null) {
                                    PlayerItemDelivery.deliver(prPlayer, List.of(removedItem));
                                } else if (player.isOnline()) {
                                    if (!player.getInventory().addItem(removedItem).isEmpty())
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.AUCTION_HOUSE,
                                                player,
                                                "Could not store returned item without player data (listing "
                                                        + auctionHouseItem.getAuctionId() + ")"
                                        );
                                } else {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.AUCTION_HOUSE,
                                            "Could not restore failed auction item for "
                                                    + player.getUniqueId() + " (listing " + auctionHouseItem.getAuctionId() + ")"
                                    );
                                }
                                DEBUG_LOGGER.error(
                                        DebugSourceImpl.AUCTION_HOUSE,
                                        player,
                                        "Failed to create auction " + auctionHouseItem.getAuctionId()
                                                + " for player " + player.getUniqueId()
                                );
                            }))
                    );
                }
        );

        this.setButton(
                this.staticPane,
                "cancel",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sound.get("auction-house-click").play(player);
                    this.taskScheduler.schedule(Tasks.sync(PRSkyblock.INSTANCE, ctx ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));
                }
        );

        final GuiItem display = new GuiItem(clone);
        final Set<Integer> slots = this.items.get("item").slots();
        for (int slot : slots)
            this.staticPane.addItem(display, Slot.fromIndex(slot));

        this.addPane(Slot.fromIndex(0), this.staticPane);
    }

    private @NotNull UUID getRandomId() {
        UUID uuid = UUID.randomUUID();
        while (this.auctionHouseManager.has(uuid))
            uuid = UUID.randomUUID();

        return uuid;
    }
}
