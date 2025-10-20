package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionConfirmListingGUI extends ChestGui {

    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sound = INSTANCE.getSounds();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();

    private final Pattern pattern = new Pattern(
            "111102222"
    );

    private final @NotNull ItemStack item;
    private final long price;

    private final PatternPane pane = new PatternPane(0, 0, 9, 1, this.pattern);

    public AuctionConfirmListingGUI(@NotNull ItemStack item, long price) {
        super(1, ComponentHolder.of(ColorUtils.color(AuctionHouseConfig.CONFIRM_LISTING_GUI_TITLE.get())));
        this.item = item;
        this.price = price;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        final ItemStack clone = this.item.clone();
        final String priceFormatted = BALANCE_FORMAT.format(this.price);
        this.pane.bindItem(
                '1',
                new GuiItem(AuctionHouseConfig.ACCEPT_LISTING.get().clone()
                        .setTagResolvers(
                                Placeholder.parsed("price", priceFormatted)
                        )
                        .build(), event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));

                    final AuctionHouseItem auctionHouseItem = new AuctionHouseItem(
                            this.getRandomId(),
                            player.getUniqueId(),
                            this.price,
                            item.clone(),
                            System.currentTimeMillis() + AuctionHouseConfig.EXPIRE_TIME.get()
                    );

                    this.item.setAmount(0);
                    this.auctionHouseManager.addItemAsync(auctionHouseItem);
                    player.sendMessage(ColorUtils.color(
                            MLPMessages.AUCTION_CREATED.get(),
                            Placeholder.parsed("price", priceFormatted)
                    ));
                    this.sound.get("auction-item-added").play(player);
                }));

        this.pane.bindItem('2', new GuiItem(
                AuctionHouseConfig.CANCEL_LISTING.get().build(),
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sound.get("auction-house-click").play(player);
                    this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
                    ));
                }));

        this.pane.bindItem('0', new GuiItem(clone));

        this.addPane(this.pane);
    }

    private @NotNull UUID getRandomId() {
        UUID uuid = UUID.randomUUID();
        while (this.auctionHouseManager.has(uuid))
            uuid = UUID.randomUUID();

        return uuid;
    }
}
