package gg.mylittleplanet.skyblock.auction_house.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.component.PagingButtons;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class MyAuctionItemsGUI extends ChestGui {

    private final TaskScheduler taskScheduler = MLPSkyblock.INSTANCE.getTaskScheduler();
    private final AuctionHouseManager auctionHouseManager = MLPSkyblock.INSTANCE.getAuctionHouseManager();
    private final PaginatedPane itemsPane = new PaginatedPane(0, 0, 9, 5, Pane.Priority.LOW);
    private final StaticPane optionsPane = new StaticPane(0, 5, 9, 1);

    private final @NotNull MLPPlayer player;
    public MyAuctionItemsGUI(@NotNull MLPPlayer player) {
        super(6, ComponentHolder.of(ColorUtils.color("My Items")));
        this.player = player;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));
        final List<GuiItem> items = new ArrayList<>();
        for (AuctionHouseItem item : this.auctionHouseManager.getValues())
            if (item.getSellerId().equals(player.getPlayerId()))
                items.add(this.getItemButton(item));

        this.itemsPane.populateWithGuiItems(items);
        this.addPane(this.itemsPane);

        this.optionsPane.addItem(new GuiItem(MLPConfig.Auctions.RETURN_ITEM.build(), event ->
                this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> new AuctionHouseGUI(this.player).show(event.getWhoClicked())))), 0, 0);
        this.addPane(this.optionsPane);

        final PagingButtons pagingButtons = new PagingButtons(Slot.fromXY(3, 5), 3, this.itemsPane);
        pagingButtons.setBackwardButton(new GuiItem(MLPConfig.Auctions.PREVIOUS_PAGE.build()));
        pagingButtons.setForwardButton(new GuiItem(MLPConfig.Auctions.NEXT_PAGE.build()));
        pagingButtons.setPriority(Pane.Priority.HIGH);

        this.addPane(pagingButtons);
    }

    private GuiItem getItemButton(AuctionHouseItem item) {
        final List<Component> lore = ColorUtils.color(MLPMessages.AUCTION_CANCEL_LORE.getValue(),
                Placeholder.parsed("price", item.getFormattedPrice()),
                Placeholder.parsed("expiry", item.getFormattedTimeRemaining()));

        return new GuiItem(new ItemBuilder(item.getItemStack())
                .appendLore(lore).build(), event -> {
            final Player player = (Player) event.getWhoClicked();

            this.auctionHouseManager.removeItem(item, result -> {
                if (result) {
                    this.taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> player.closeInventory()));
                    player.getInventory().addItem(item.getItemStack());
                    player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_ITEM_CLAIMED.getValue()));
                    return;
                }

                player.sendMessage(ColorUtils.color(MLPMessages.AUCTION_CLAIM_FAILED.getValue()));
            });
        });
    }
}
