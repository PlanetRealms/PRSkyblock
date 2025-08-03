package gg.mylittleplanet.skyblock.planet.bin;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig.GUI;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBinGUI extends ChestGui {
    private final PaginatedPane itemsPane;
    private final StaticPane pageNavigationPane;
    private final StaticPane clearButtonPane;

    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final PlanetData planetData;
    private final PlanetBinConfig planetBinConfig;
    private final GUI guiConfig;
    private final List<BinnedItem> binnedItems;

    public PlanetBinGUI(@NotNull PlanetData planetData, @NotNull CompletableFuture<Void> guiInit) {
        super(
                getRows(filterBinnedItems(planetData).size()),
                ComponentHolder.of(ColorUtils.color(planetData.getPlanetConfig().bin().getGui().title()))
        );

        this.planetData = planetData;
        this.planetBinConfig = planetData.getPlanetConfig().bin();
        this.guiConfig = planetBinConfig.getGui();
        this.binnedItems = planetData.getBinnedItems();

        final int rows = getRows(binnedItems.size());

        this.itemsPane = new PaginatedPane(0, 0, 9, rows - 1);
        this.pageNavigationPane = new StaticPane(0, rows - 1, 9, 1, Pane.Priority.LOW);
        this.clearButtonPane = new StaticPane(4, rows - 1, 1, 1, Pane.Priority.NORMAL);

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            this.initialize();
            guiInit.complete(null);
        }));
    }

    private static int getRows(int itemCount) {
        int calculatedRows = (int) Math.ceil(itemCount / 9f) + 1; // +1 for the navigation row
        return Math.max(2, Math.min(calculatedRows, 6)); // Cap at maximum of 6 rows
    }

    public static List<BinnedItem> filterBinnedItems(PlanetData planetData) {
        // Get a thread-safe copy of the binned items
        final List<BinnedItem> binnedItems = List.copyOf(planetData.getBinnedItems());

        // Track expired items
        final List<BinnedItem> expiredItems = binnedItems.stream()
                .filter(BinnedItem::isExpired)
                .toList();

        // If we found expired items, update the original list safely
        if (!expiredItems.isEmpty()) {
            synchronized (planetData.getBinnedItemsLock()) {
                // Re-check and remove only if they still exist and are expired
                final boolean changedList = planetData.getBinnedItems().removeIf(item ->
                        expiredItems.stream().anyMatch(expired ->
                                expired.equals(item) && item.isExpired()));

                if (changedList) {
                    // save the changes to the binned items
                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                            PLANET_DATA_MANAGER.saveValue(planetData)
                    ));
                }
            }
        }

        // Return the updated list
        return new ArrayList<>(planetData.getBinnedItems());
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        filterBinnedItems(planetData);

        this.itemsPane.clear();
        this.pageNavigationPane.clear();
        this.clearButtonPane.clear();

        this.itemsPane.populateWithGuiItems(List.copyOf(binnedItems).stream()
                .map(this::getItemGuiButton)
                .toList()
        );
        this.clearButtonPane.addItem(this.getClearButton(), 0, 0);

        // NO PAGINATION NOW
        if (itemsPane.getPage() > 0)
            this.pageNavigationPane.addItem(this.getPreviousPageButton(), 2, 0);
        if (itemsPane.getPage() < (itemsPane.getPages() - 1))
            this.pageNavigationPane.addItem(this.getNextPageButton(), 6, 0);

        this.addPane(itemsPane);
        this.addPane(pageNavigationPane);
        this.addPane(clearButtonPane);
    }

    private GuiItem getItemGuiButton(BinnedItem binnedItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed(
                "expiry_time",
                planetBinConfig.getExpirationFormatter().format(Instant.ofEpochMilli(binnedItem.expiration())
                        .atZone(ZoneId.systemDefault())
                ));
        return new GuiItem(new ItemBuilder(binnedItem.itemStack())
                .appendLore(
                        guiConfig.binItemAppendLore().stream()
                                .map(str -> ColorUtils.color(
                                        str,
                                        expiryPlaceholder
                                ))
                                .toList()
                )
                .build(),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity player = event.getWhoClicked();

                    if (binnedItem.isExpired()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_EXPIRED.getValue()));
                        SOUNDS.get("planet-bin-item-expired").play(player);

                        this.reloadGui(player);
                        return;
                    }

                    // delete item
                    if (event.isRightClick()) {
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {

                            synchronized (planetData.getBinnedItemsLock()) {
                                if (planetData.getBinnedItems().remove(binnedItem)) {
                                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx2 ->
                                            PLANET_DATA_MANAGER.saveValue(planetData)
                                    ));
                                } else {
                                    player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                    SOUNDS.get("unexpected-error").play(player);
                                    INSTANCE.getLogger().severe("Failed to delete item from bin: " + binnedItem + " for planet: " + planetData.getPlanetId());
                                    return;
                                }
                            }

                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_DELETED.getValue()));
                            SOUNDS.get("planet-bin-item-deleted").play(player);

                            this.reloadGui(player);
                        }));
                    } else if (event.isLeftClick()) {
                        if (!InvUtils.canFit(player.getInventory())) {
                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_TAKE_INV_FULL.getValue()));
                            SOUNDS.get("planet-bin-item-take-inv-full").play(player);
                            return;
                        }

                        // take item
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                            synchronized (planetData.getBinnedItemsLock()) {
                                if (planetData.getBinnedItems().remove(binnedItem)) {
                                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx2 ->
                                            PLANET_DATA_MANAGER.saveValue(planetData)
                                    ));

                                    player.getInventory().addItem(binnedItem.itemStack());
                                    player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_TAKE_SUCCESS.getValue()));
                                    SOUNDS.get("planet-bin-item-take-success").play(player);
                                } else {
                                    player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                    SOUNDS.get("unexpected-error").play(player);
                                }
                            }

                            this.reloadGui(player);
                        }));
                    }
                }
        );
    }

    private void reloadGui(HumanEntity player) {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
            this.initialize();
            this.update();
        }));
    }

    private GuiItem getClearButton() {
        return new GuiItem(guiConfig.clearBinButton().build(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity player = event.getWhoClicked();

                    if (!event.isShiftClick()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_SHIFT_CLICK_TO_CLEAR.getValue()));
                        SOUNDS.get("planet-bin-shift-click-to-clear").play(player);
                        return;
                    }

                    if (binnedItems.isEmpty()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ALREADY_EMPTY.getValue()));
                        SOUNDS.get("planet-bin-already-empty").play(player);
                        return;
                    }

                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                        synchronized (planetData.getBinnedItemsLock()) {
                            binnedItems.clear();
                            itemsPane.setPage(0);

                            TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx2 ->
                                    PLANET_DATA_MANAGER.saveValue(planetData)
                            ));
                        }

                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_CLEARED.getValue()));
                        SOUNDS.get("planet-bin-cleared").play(player);

                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx3 -> {
                            this.initialize();
                            this.update();
                        }));
                    }));
                }
        );
    }

    private GuiItem getNextPageButton() {
        return new GuiItem(
                guiConfig.nextPageButton().build(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() + 1);

                    this.initialize();
                    this.update();
                }
        );
    }

    private GuiItem getPreviousPageButton() {
        return new GuiItem(
                guiConfig.previousPageButton().build(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() - 1);

                    this.initialize();
                    this.update();
                }
        );
    }
}
