package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class SellGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    private final OutlinePane outlinePane;
    private List<ItemStack> itemsToSell = new ArrayList<>();

    public SellGUI() {
        super("sell");
        this.outlinePane = new OutlinePane(0, 0, 9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.addResolver(Placeholder.parsed("total_worth", "0"));

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setOnBottomDrag(event -> event.setCancelled(true));
        this.setOnBottomClick(event -> {
            event.setCancelled(true);

            if (event.getCurrentItem() == null) return;
            final ItemStack itemStack = event.getCurrentItem().clone();
            final var type = itemStack.getType();
            final var itemMeta = itemStack.getItemMeta();

            if (ItemWorthConfig.isBlacklisted(type, itemMeta))
                return;

            final int worth = ItemWorthConfig.getWorth(type, itemMeta);
            if (worth <= 0) return;

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                event.getWhoClicked().getInventory().setItem(event.getSlot(), null);

                this.itemsToSell.add(itemStack);
                this.setAllItems();
            }));
        });

        this.setOnClose(event -> {
            final int totalWorth = this.getTotalWorth();
            final HumanEntity clicker = event.getPlayer();
            if (totalWorth <= 0) {
                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.SELL_GUI_NOTHING_TO_SELL.get()
                ));
                sounds.get("sell-gui-nothing-to-sell").play(clicker);
                return;
            }

            final MLPPlayer player = playerManager.getFromCache(clicker.getUniqueId());
            player.modifyCurrencySafely(MLPEconomyType.MONEY, totalWorth);

            clicker.sendMessage(ColorUtils.color(
                    MLPMessages.SELL_GUI_SOLD.get(),
                    Placeholder.parsed("item_count", String.valueOf(this.itemsToSell.stream()
                            .mapToInt(ItemStack::getAmount)
                            .sum())
                    ),
                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
            ));
            sounds.get("sell-gui-sold").play(clicker);

            this.itemsToSell.clear();

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
            ));
        });

        this.addPane(this.outlinePane);
    }

    private void setAllItems() {
        this.outlinePane.clear();
        this.itemsToSell = ItemStackUtils.merge(this.itemsToSell);

        for (final ItemStack item : this.itemsToSell) {
            final GuiItem guiItem = this.getSellItem(item);
            this.outlinePane.addItem(guiItem);
        }

        this.clearResolvers();
        this.addResolver(Placeholder.parsed("total_worth", String.valueOf(this.getTotalWorth())));
        this.updateTitle();

        this.update();
    }

    private GuiItem getSellItem(ItemStack itemStack) {
        return new GuiItem(new ItemBuilder(itemStack)
                .appendLore(ItemWorthConfig.LORE.get().stream()
                        .map(str -> {
                            final int worth = ItemWorthConfig.getWorth(itemStack.getType(), itemStack.getItemMeta());
                            return ColorUtils.color(
                                    str,
                                    Placeholder.parsed("worth", String.valueOf(worth)),
                                    Placeholder.parsed("total_worth", String.valueOf(worth * itemStack.getAmount())
                                    ));
                        })
                        .toList()
                )
                .build(),
                event -> {
                    event.setCancelled(true);

                    this.itemsToSell.remove(itemStack);

                    final HumanEntity clicker = event.getWhoClicked();
                    final Collection<ItemStack> unAdded = clicker.getInventory().addItem(itemStack).values();
                    if (!unAdded.isEmpty()) {
                        final MLPPlayer player = playerManager.getFromCache(clicker.getUniqueId());
                        player.addLostItems(unAdded);
                    }

                    this.setAllItems();
                });
    }

    private int getTotalWorth() {
        return this.itemsToSell.stream()
                .mapToInt(item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) * item.getAmount())
                .sum();
    }
}
