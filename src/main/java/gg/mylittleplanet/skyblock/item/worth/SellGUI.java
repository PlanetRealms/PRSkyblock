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
import gg.mylittleplanet.skyblock.player.event.PlayerSellEvent;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import gg.mylittleplanet.toolkit.utils.ItemStackUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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

            if (!event.isRightClick() && !event.isLeftClick())
                return;

            if (event.getCurrentItem() == null) return;
            final ItemStack itemStack = event.getCurrentItem().clone();
            final var type = itemStack.getType();
            final var itemMeta = itemStack.getItemMeta();

            if (ItemWorthConfig.isBlacklisted(type, itemMeta))
                return;

            final int worth = ItemWorthConfig.getWorth(type, itemMeta);
            if (worth <= 0) return;

            final HumanEntity clicker = event.getWhoClicked();
            final PlayerInventory inventory = clicker.getInventory();

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                if (event.isLeftClick()) {
                    if (!InvUtils.canFit(this.getInventory(), itemStack))
                        return;
                    inventory.setItem(event.getSlot(), null);
                    this.itemsToSell.add(itemStack);
                    this.setAllItems();
                } else if (event.isRightClick()) {
                    final ItemStack[] items = Arrays.stream(inventory.getStorageContents())
                            .filter(item -> item != null && item.isSimilar(itemStack))
                            .toArray(ItemStack[]::new);
                    if (!InvUtils.canFit(this.getInventory(), items))
                        return;
                    inventory.removeItem(items);
                    this.itemsToSell.addAll(Arrays.asList(items));
                    this.setAllItems();
                }
            }));
        });

        this.setOnClose(event -> {
            int totalWorth = this.getTotalWorth();
            final Player clicker = (Player) event.getPlayer();
            // this is done to reset the fake item lores for the sell gui
            if (!Bukkit.isStopping())
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> clicker.updateInventory()));

            if (totalWorth <= 0) {
                clicker.sendMessage(ColorUtils.color(
                        MLPMessages.SELL_GUI_NOTHING_TO_SELL.get()
                ));
                sounds.get("sell-gui-nothing-to-sell").play(clicker);
                return;
            }

            final Map<ItemStack, Integer> worthMap = this.itemsToSell.stream()
                    .collect(Collectors.toMap(
                                    item -> item,
                                    item -> ItemWorthConfig.getWorth(item.getType(), item.getItemMeta()) * item.getAmount()
                            )
                    );

            final MLPPlayer mlpPlayer = playerManager.getFromCache(clicker.getUniqueId());
            new PlayerSellEvent(mlpPlayer, worthMap).callEvent();

            totalWorth = worthMap.values()
                    .stream()
                    .mapToInt(value -> value)
                    .sum();


            mlpPlayer.modifyCurrencySafely(MLPEconomyType.MONEY, totalWorth);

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

            if (Bukkit.isStopping()) return;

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

                    if (!event.isLeftClick() && !event.isRightClick())
                        return;

                    final HumanEntity clicker = event.getWhoClicked();
                    final PlayerInventory inventory = clicker.getInventory();

                    // Prepare list of stacks to return to player:
                    final List<ItemStack> toReturn = new ArrayList<>();
                    if (event.isRightClick()) {
                        toReturn.addAll(this.itemsToSell.stream()
                                .filter(s -> s != null && s.isSimilar(itemStack))
                                .toList()
                        );
                    } else if (event.isLeftClick()) {
                        // Single action: return only the clicked stack
                        toReturn.add(itemStack);
                    }

                    if (toReturn.isEmpty()) return;

                    toReturn.forEach(item -> this.itemsToSell.remove(item));

                    // Try to add all prepared stacks to the player's inventory.
                    // Collect anything that couldn't be added.
                    final List<ItemStack> couldNotAdd = new ArrayList<>();
                    for (ItemStack stack : toReturn) {
                        final var leftovers = inventory.addItem(stack).values();
                        leftovers.forEach(left -> couldNotAdd.add(left.clone()));
                    }

                    // If any items couldn't be added to inventory, persist them as lost items for the player.
                    if (!couldNotAdd.isEmpty()) {
                        final MLPPlayer player = playerManager.getFromCache(clicker.getUniqueId());
                        player.addLostItems(couldNotAdd);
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
