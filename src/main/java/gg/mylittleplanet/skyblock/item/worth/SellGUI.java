package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class SellGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane outlinePane;
    private List<ItemStack> itemsToSell = new ArrayList<>();

    public SellGUI() {
        super("sell", Placeholder.parsed("total_worth", "0"));
        this.outlinePane = new OutlinePane(0, 0, 9, this.getRows());
        this.outlinePane.applyMask(this.mask);

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setOnBottomDrag(event -> event.setCancelled(true));
        this.setOnBottomClick(event -> {
            event.setCancelled(true);

            if (event.getCurrentItem() == null) return;
            final ItemStack itemStack = event.getCurrentItem().clone();

            if (ItemWorthConfig.isBlacklisted(itemStack))
                return;

            final int worth = ItemWorthConfig.getWorth(itemStack);
            if (worth <= 0) return;

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                event.getWhoClicked().getInventory().setItem(event.getSlot(), null);

                this.itemsToSell.add(itemStack);
                this.setAllItems();
            }));
        });

        this.setOnClose(event -> {
            System.out.println("ITEMS TO SELL = " + this.itemsToSell);

            // FIXME finish selling of items

            this.itemsToSell.clear();
        });

        this.addPane(this.outlinePane);
    }

    private void setAllItems() {
        this.outlinePane.clear();

        System.out.println("ITEMS BEFORE MERGE = " + this.itemsToSell);
        this.itemsToSell = ItemStackUtils.merge(this.itemsToSell);
        System.out.println("ITEMS AFTER MERGE = " + this.itemsToSell);

        for (final ItemStack item : this.itemsToSell) {
            final GuiItem guiItem = this.getSellItem(item);
            this.outlinePane.addItem(guiItem);
        }

        this.setTitle(ComponentHolder.of(
                ColorUtils.color(
                        config.getTitle(),
                        Placeholder.parsed("total_worth", String.valueOf(this.getTotalWorth()))
                )
        ));

        this.update();
    }

    private GuiItem getSellItem(ItemStack itemStack) {
        return new GuiItem(new ItemBuilder(itemStack)
                .appendLore(ItemWorthConfig.LORE.get().stream()
                        .map(str -> {
                            final int worth = ItemWorthConfig.getWorth(itemStack);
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
                .mapToInt(item -> ItemWorthConfig.getWorth(item) * item.getAmount())
                .sum();
    }
}
