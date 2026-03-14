package gg.mylittleplanet.skyblock.player.lost_items;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.lost_items.PlayerLostItemsConfig.GUI;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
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

public class PlayerLostItemsGUI extends ChestGui {
    private PaginatedPane itemsPane;
    private StaticPane pageNavigationPane;
    private StaticPane clearButtonPane;

    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();

    private final MLPPlayer mlpPlayer;
    private List<LostItem> lostItems;

    public PlayerLostItemsGUI(@NotNull MLPPlayer mlpPlayer) {
        super(
                getRows(filterLostItems(mlpPlayer).size()),
                ComponentHolder.of(ColorUtils.color(GUI.TITLE.get()))
        );

        this.mlpPlayer = mlpPlayer;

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

    private static int getRows(int itemCount) {
        int calculatedRows = (int) Math.ceil(itemCount / 9f) + 1; // +1 for the navigation row
        return Math.max(2, Math.min(calculatedRows, 6)); // Cap at maximum of 6 rows
    }

    private static List<LostItem> filterLostItems(MLPPlayer player) {
        player.filterLostItems();
        return new ArrayList<>(player.getLostItems());
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.getPanes().clear();

        this.lostItems = List.copyOf(mlpPlayer.getLostItems());

        final int rows = getRows(lostItems.size());

        this.itemsPane = new PaginatedPane(9, rows - 1);
        this.pageNavigationPane = new StaticPane(9, 1, Pane.Priority.LOW);
        this.clearButtonPane = new StaticPane(1, 1, Pane.Priority.NORMAL);

        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.itemsPane.populateWithGuiItems(lostItems.stream()
                .map(this::getItemGuiButton)
                .map(button -> (GuiItem) button)
                .toList()
        );
        this.clearButtonPane.addItem(this.getClearButton(), 0, 0);

        if (itemsPane.getPage() > 0)
            this.pageNavigationPane.addItem(this.getPreviousPageButton(), 2, 0);
        if (itemsPane.getPage() < (itemsPane.getPages() - 1))
            this.pageNavigationPane.addItem(this.getNextPageButton(), 6, 0);

        this.addPane(Slot.fromIndex(0), itemsPane);
        this.addPane(Slot.fromXY(0, rows - 1), pageNavigationPane);
        this.addPane(Slot.fromXY(4, rows - 1), clearButtonPane);
    }

    private GuiButton getItemGuiButton(LostItem lostItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed(
                "expiry_time",
                TimeUtils.formatTime((lostItem.expiresAt().getTime() - System.currentTimeMillis()) / 1000)
        );
        return new GuiButton(new ItemBuilder(lostItem.itemStack())
                .appendLore(
                        GUI.ITEM_APPEND_LORE.get().stream()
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

                    if (lostItem.isExpired()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_EXPIRED.get()));
                        SOUNDS.get("player-lost-items-expired").play(player);

                        this.reloadGui();
                        return;
                    }

                    // delete item
                    if (event.isRightClick()) {
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {

                            synchronized (mlpPlayer.getLostItemsLock()) {
                                mlpPlayer.getLostItems().remove(lostItem);
                            }

                            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_DELETED.get()));
                            SOUNDS.get("player-lost-items-deleted").play(player);

                            this.reloadGui();
                        }));
                    } else if (event.isLeftClick()) {
                        if (!InvUtils.canFit(player.getInventory(), lostItem.itemStack())) {
                            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_TAKE_INV_FULL.get()));
                            SOUNDS.get("player-lost-items-take-inv-full").play(player);
                            return;
                        }

                        // take item
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                            synchronized (mlpPlayer.getLostItemsLock()) {
                                if (mlpPlayer.getLostItems().remove(lostItem)) {
                                    player.getInventory().addItem(lostItem.itemStack());
                                    player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_TAKE_SUCCESS.get()));
                                    SOUNDS.get("player-lost-items-take-success").play(player);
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
            filterLostItems(mlpPlayer);
            this.initialize();
            this.update();
        }));
    }

    private GuiButton getClearButton() {
        return new GuiButton(GUI.CLEAR_BUTTON.get().clone().build(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity player = event.getWhoClicked();

                    if (!event.isShiftClick()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_SHIFT_CLICK_TO_CLEAR.get()));
                        SOUNDS.get("player-lost-items-shift-click-to-clear").play(player);
                        return;
                    }

                    if (lostItems.isEmpty()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_ALREADY_EMPTY.get()));
                        SOUNDS.get("player-lost-items-already-empty").play(player);
                        return;
                    }

                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                        synchronized (mlpPlayer.getLostItemsLock()) {
                            if (mlpPlayer.getLostItems().removeAll(lostItems)) {
                                itemsPane.setPage(0);
                            }
                        }

                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_CLEARED.get()));
                        SOUNDS.get("player-lost-items-cleared").play(player);

                        this.reloadGui();
                    }));
                }
        );
    }

    private GuiButton getNextPageButton() {
        return new GuiButton(
                GUI.NEXT_PAGE_BUTTON.get().clone().build(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() + 1);

                    this.reloadGui();
                }
        );
    }

    private GuiButton getPreviousPageButton() {
        return new GuiButton(
                GUI.PREVIOUS_PAGE_BUTTON.get().clone().build(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() - 1);

                    this.reloadGui();
                }
        );
    }
}
