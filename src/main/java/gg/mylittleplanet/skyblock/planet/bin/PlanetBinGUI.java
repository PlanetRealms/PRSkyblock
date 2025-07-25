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
import org.jetbrains.annotations.NotNull;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBinGUI extends ChestGui {
    private final PaginatedPane itemsPane;
    private final StaticPane pageNavigationPane;
    private final StaticPane clearButtonPane;

    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final PlanetData planetData;
    private final GUI guiConfig;
    private final List<BinnedItem> binnedItems;

    public PlanetBinGUI(@NotNull PlanetData planetData) {
        super(
                getRows(filterBinnedItems(planetData).size()),
                ComponentHolder.of(ColorUtils.color(planetData.getPlanetConfig().bin().gui().title()))
        );

        this.planetData = planetData;
        this.guiConfig = planetData.getPlanetConfig().bin().gui();
        this.binnedItems = planetData.getBinnedItems();

        final int rows = getRows(binnedItems.size());

        this.itemsPane = new PaginatedPane(0, 0, 9, rows - 1);
        this.pageNavigationPane = new StaticPane(0, rows - 1, 9, 1, Pane.Priority.LOW);
        this.clearButtonPane = new StaticPane(4, rows - 1, 1, 1, Pane.Priority.NORMAL);

        this.initialize();
    }

    private static int getRows(int itemCount) {
        int calculatedRows = (int) Math.ceil(itemCount / 9f) + 1; // +1 for the navigation row
        return Math.max(2, Math.min(calculatedRows, 6)); // Cap at maximum of 6 rows
    }

    private static List<BinnedItem> filterBinnedItems(PlanetData planetData) {
        final List<BinnedItem> binnedItems = planetData.getBinnedItems();
        final boolean changedList = binnedItems.removeIf(BinnedItem::isExpired);
        if (changedList) {
            // save the changes to the binned items
            TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                    PLANET_DATA_MANAGER.saveValue(planetData)
            ));
        }

        return binnedItems;
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.itemsPane.clear();
        this.pageNavigationPane.clear();
        this.clearButtonPane.clear();

        this.itemsPane.populateWithGuiItems(binnedItems.stream()
                .map(this::getItemGuiButton)
                .toList()
        );
        this.clearButtonPane.addItem(this.getClearButton(), 0, 0);

        this.addPane(itemsPane);
        this.addPane(pageNavigationPane);
        this.addPane(clearButtonPane);
    }

    private GuiItem getItemGuiButton(BinnedItem binnedItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed("expiry_time", EXPIRATION_FORMATTER.format(Instant.ofEpochMilli(binnedItem.expiration())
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

                        this.initialize();
                        this.update();

                        return;
                    }

                    // delete item
                    if (event.isLeftClick()) {
                        if (planetData.getBinnedItems().remove(binnedItem)) {
                            TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                                    PLANET_DATA_MANAGER.saveValue(planetData)
                            ));

                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_DELETED.getValue()));
                            SOUNDS.get("planet-bin-item-deleted").play(player);

                            this.initialize();
                            this.update();
                        } else {
                            player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                            SOUNDS.get("unexpected-error").play(player);
                            INSTANCE.getLogger().severe("Failed to delete item from bin: " + binnedItem + " for planet: " + planetData.getPlanetId());
                        }
                        return;
                    } else if (event.isRightClick()) {
                        if (!InvUtils.canFit(player.getInventory())) {
                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_TAKE_INV_FULL.getValue()));
                            SOUNDS.get("planet-bin-item-take-inv-full").play(player);
                            return;
                        }

                        // take item
                        if (planetData.getBinnedItems().remove(binnedItem)) {
                            TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                                    PLANET_DATA_MANAGER.saveValue(planetData)
                            ));

                            player.getInventory().addItem(binnedItem.itemStack());
                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_TAKE_SUCCESS.getValue()));
                            SOUNDS.get("planet-bin-item-take-success").play(player);
                        } else {
                            player.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                            SOUNDS.get("unexpected-error").play(player);
                        }

                        this.initialize();
                        this.update();
                    }
                }
        );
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

                    binnedItems.clear();

                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx ->
                            PLANET_DATA_MANAGER.saveValue(planetData)
                    ));

                    player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_CLEARED.getValue()));
                    SOUNDS.get("planet-bin-cleared").play(player);

                    this.initialize();
                    this.update();
                }
        );
    }
}
