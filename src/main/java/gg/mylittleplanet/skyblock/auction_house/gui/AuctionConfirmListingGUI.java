package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionConfirmListingGUI extends ConfigChestGUI {
    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sound = INSTANCE.getSounds();
    private final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();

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
                }
        );

        this.setButton(
                this.staticPane,
                "cancel",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    this.sound.get("auction-house-click").play(player);
                    this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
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
