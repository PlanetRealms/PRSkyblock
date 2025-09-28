package gg.mylittleplanet.skyblock.planet.bin;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.gui.pane.PaginatedMaskPane;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetBinGUI extends ConfigChestGUI {
    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final PlanetBinGUIConfig binConfig;
    private final PlanetData planetData;
    private List<BinnedItem> binnedItems;

    public PlanetBinGUI(@NotNull PlanetData planetData) {
        super("planet_bin");

        this.planetData = planetData;
        this.binConfig = (PlanetBinGUIConfig)super.config;
        this.itemsPane = new PaginatedMaskPane(0, 0, 9, this.getRows());
        this.optionsPane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.LOW);

        this.initialize();

        this.runUpdateTask();
    }

    private void runUpdateTask() {
        TASK_SCHEDULER.schedule(Tasks.timerAsync(INSTANCE, 20L, 20L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }
            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx2 -> this.reloadGui()));
        }));
    }

    private static List<BinnedItem> filterBinnedItems(PlanetData planetData) {
        planetData.filterBinnedItems();
        return new ArrayList<>(planetData.getBinnedItems());
    }

    @Override
    protected void fill() {
        this.binnedItems = List.copyOf(planetData.getBinnedItems());

        this.itemsPane.clear();

        this.itemsPane.populateWithGuiItems(this.binnedItems.stream()
                        .map(this::getItemGuiButton)
                        .toList(),
                new Mask(this.binConfig.getItemPattern())
        );

        final GUIConfig.GUIButton clearButton = this.binConfig.getItems().get("clear");
        this.optionsPane.addItem(new GuiItem(clearButton.itemBuilder().build(), event -> {
            final HumanEntity player = event.getWhoClicked();

            if (!event.isShiftClick()) {
                player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_SHIFT_CLICK_TO_CLEAR.get()));
                SOUNDS.get("planet-bin-shift-click-to-clear").play(player);
                return;
            }

            if (binnedItems.isEmpty()) {
                player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ALREADY_EMPTY.get()));
                SOUNDS.get("planet-bin-already-empty").play(player);
                return;
            }

            TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                synchronized (planetData.getBinnedItemsLock()) {
                    if (planetData.getBinnedItems().removeAll(binnedItems)) {
                        // itemsPane.setPage(0);

                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx2 ->
                                PLANET_DATA_MANAGER.saveValue(planetData)
                        ));
                    }
                }

                player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_CLEARED.get()));
                SOUNDS.get("planet-bin-cleared").play(player);

                this.reloadGui();
            }));
        }), Slot.fromIndex(clearButton.slot()));

        this.addPane(itemsPane);
        this.addPane(optionsPane);
    }

    private GuiItem getItemGuiButton(BinnedItem binnedItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed(
                "expiry_time",
                TimeUtils.formatTime((binnedItem.expiration() - System.currentTimeMillis()) / 1000)
        );

        return new GuiItem(new ItemBuilder(binnedItem.itemStack())
                .appendLore(
                        this.binConfig.getItemLore().stream()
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
                        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_EXPIRED.get()));
                        SOUNDS.get("planet-bin-setDisplayItem-expired").play(player);

                        this.reloadGui();
                        return;
                    }

                    // delete setDisplayItem
                    if (event.isRightClick()) {
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {

                            synchronized (planetData.getBinnedItemsLock()) {
                                if (planetData.getBinnedItems().remove(binnedItem)) {
                                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx2 ->
                                            PLANET_DATA_MANAGER.saveValue(planetData)
                                    ));
                                }
                            }

                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_DELETED.get()));
                            SOUNDS.get("planet-bin-setDisplayItem-deleted").play(player);

                            this.reloadGui();
                        }));
                    } else if (event.isLeftClick()) {

                        if (!InvUtils.canFit(player.getInventory(), binnedItem.itemStack())) {
                            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_TAKE_INV_FULL.get()));
                            SOUNDS.get("planet-bin-setDisplayItem-take-inv-full").play(player);
                            return;
                        }

                        // take setDisplayItem
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                            synchronized (planetData.getBinnedItemsLock()) {
                                if (planetData.getBinnedItems().remove(binnedItem)) {
                                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx2 ->
                                            PLANET_DATA_MANAGER.saveValue(planetData)
                                    ));

                                    player.getInventory().addItem(binnedItem.itemStack());
                                    player.sendMessage(ColorUtils.color(MLPMessages.PLANET_BIN_ITEM_TAKE_SUCCESS.get()));
                                    SOUNDS.get("planet-bin-setDisplayItem-take-success").play(player);
                                }
                            }

                            this.reloadGui();
                        }));
                    }
                }
        );
    }

    private void reloadGui() {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
            filterBinnedItems(planetData);
            this.updateDefaults();
        }));
    }
}
