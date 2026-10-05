package com.planetrealms.skyblock.planet.bin;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Mask;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.pane.PaginatedMaskPane;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetBinGUI extends ConfigChestGUI {
    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;

    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    private final PlanetBinGUIConfig binConfig;
    private final PlanetData planetData;
    private Set<BinnedItem> binnedItems;

    public PlanetBinGUI(@NotNull PlanetData planetData) {
        super("planet_bin");

        this.planetData = planetData;
        this.binConfig = (PlanetBinGUIConfig) super.config;
        this.itemsPane = new PaginatedMaskPane(9, this.getRows());
        this.optionsPane = new StaticPane(9, this.getRows(), Pane.Priority.LOW);

        filterBinnedItems(planetData);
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

    private static void filterBinnedItems(PlanetData planetData) {
        planetData.filterBinnedItems();
    }

    @Override
    protected void fill() {
        this.binnedItems = planetData.getBinnedItems();

        this.itemsPane.clear();

        this.itemsPane.populateWithGuiItems(this.binnedItems.stream()
                        .map(this::getItemGuiButton)
                        .toList(),
                new Mask(this.binConfig.getItemPattern())
        );

        final GUIConfig.GUIButton clearButton = this.items.get("clear");
        final GuiItem guiItem = new GuiItem(clearButton.itemBuilder().build(), event -> {
            final HumanEntity player = event.getWhoClicked();

            if (!event.isShiftClick()) {
                player.sendMessage(ColorUtils.color(PRMessages.PLANET_BIN_SHIFT_CLICK_TO_CLEAR.get()));
                SOUNDS.get("planet-bin-shift-click-to-clear").play(player);
                return;
            }

            if (binnedItems.isEmpty()) {
                player.sendMessage(ColorUtils.color(PRMessages.PLANET_BIN_ALREADY_EMPTY.get()));
                SOUNDS.get("planet-bin-already-empty").play(player);
                return;
            }

            TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                if (planetData.removeBinnedItems(binnedItems)) {
                    // itemsPane.setPage(0);
                    PLANET_DATA_MANAGER.saveValue(planetData);
                }

                player.sendMessage(ColorUtils.color(PRMessages.PLANET_BIN_CLEARED.get()));
                SOUNDS.get("planet-bin-cleared").play(player);

                this.reloadGui();
            }));
        });

        for (int slot : clearButton.slots())
            this.optionsPane.addItem(guiItem, Slot.fromIndex(slot));

        this.addPane(Slot.fromIndex(0), itemsPane);
        this.addPane(Slot.fromIndex(0), optionsPane);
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
                        player.sendMessage(ColorUtils.color(PRMessages.PLANET_BIN_ITEM_EXPIRED.get()));
                        SOUNDS.get("planet-bin-item-expired").play(player);

                        this.reloadGui();
                        return;
                    }

                    // delete item
                    if (event.isRightClick()) {
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                            if (planetData.removeBinnedItem(binnedItem))
                                PLANET_DATA_MANAGER.saveValue(planetData);

                            player.sendMessage(ColorUtils.color(PRMessages.PLANET_BIN_ITEM_DELETED.get()));
                            SOUNDS.get("planet-bin-item-deleted").play(player);

                            this.reloadGui();
                        }));
                    } else if (event.isLeftClick()) {

                        if (!InvUtils.canFit(player.getInventory(), binnedItem.itemStack())) {
                            player.sendMessage(ColorUtils.color(PRMessages.PLANET_BIN_ITEM_TAKE_INV_FULL.get()));
                            SOUNDS.get("planet-bin-item-take-inv-full").play(player);
                            return;
                        }

                        // take item
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                            if (planetData.removeBinnedItem(binnedItem)) {
                                PLANET_DATA_MANAGER.saveValue(planetData);

                                player.getInventory().addItem(binnedItem.itemStack());
                                player.sendMessage(ColorUtils.color(
                                        PRMessages.PLANET_BIN_ITEM_TAKE_SUCCESS.get(),
                                        Placeholder.parsed("item_count", String.valueOf(binnedItem.itemStack().getAmount())),
                                        Placeholder.parsed("item", binnedItem.itemStack().getType().name())
                                ));
                                SOUNDS.get("planet-bin-item-take-success").play(player);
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
