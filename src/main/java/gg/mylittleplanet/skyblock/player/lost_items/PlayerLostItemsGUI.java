package gg.mylittleplanet.skyblock.player.lost_items;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.PaginatedPane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.lost_items.PlayerLostItemsConfig.GUI;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.InvUtils;
import gg.mylittleplanet.toolkit.utils.TimeUtils;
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
                ComponentHolder.of(ColorUtils.color(GUI.TITLE.getValue()))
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

        this.itemsPane = new PaginatedPane(0, 0, 9, rows - 1);
        this.pageNavigationPane = new StaticPane(0, rows - 1, 9, 1, Pane.Priority.LOW);
        this.clearButtonPane = new StaticPane(4, rows - 1, 1, 1, Pane.Priority.NORMAL);

        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.itemsPane.populateWithGuiItems(lostItems.stream()
                .map(this::getItemGuiButton)
                .toList()
        );
        this.clearButtonPane.addItem(this.getClearButton(), 0, 0);

        if (itemsPane.getPage() > 0)
            this.pageNavigationPane.addItem(this.getPreviousPageButton(), 2, 0);
        if (itemsPane.getPage() < (itemsPane.getPages() - 1))
            this.pageNavigationPane.addItem(this.getNextPageButton(), 6, 0);

        this.addPane(itemsPane);
        this.addPane(pageNavigationPane);
        this.addPane(clearButtonPane);
    }

    private GuiItem getItemGuiButton(LostItem lostItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed(
                "expiry_time",
                TimeUtils.formatTime((lostItem.expiration() - System.currentTimeMillis()) / 1000)
        );
        return new GuiItem(new ItemBuilder(lostItem.itemStack())
                .appendLore(
                        GUI.ITEM_APPEND_LORE.getValue().stream()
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
                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_EXPIRED.getValue()));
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

                            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_DELETED.getValue()));
                            SOUNDS.get("player-lost-items-deleted").play(player);

                            this.reloadGui();
                        }));
                    } else if (event.isLeftClick()) {
                        System.out.println("CAN FIT = " + InvUtils.canFit(player.getInventory()));
                        if (!InvUtils.canFit(player.getInventory(), lostItem.itemStack())) {
                            player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_TAKE_INV_FULL.getValue()));
                            SOUNDS.get("player-lost-items-take-inv-full").play(player);
                            return;
                        }

                        // take item
                        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                            synchronized (mlpPlayer.getLostItemsLock()) {
                                if (mlpPlayer.getLostItems().remove(lostItem)) {
                                    player.getInventory().addItem(lostItem.itemStack());
                                    player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_TAKE_SUCCESS.getValue()));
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

    private GuiItem getClearButton() {
        return new GuiItem(GUI.CLEAR_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity player = event.getWhoClicked();

                    if (!event.isShiftClick()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_SHIFT_CLICK_TO_CLEAR.getValue()));
                        SOUNDS.get("player-lost-items-shift-click-to-clear").play(player);
                        return;
                    }

                    if (lostItems.isEmpty()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_ALREADY_EMPTY.getValue()));
                        SOUNDS.get("player-lost-items-already-empty").play(player);
                        return;
                    }

                    TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
                        synchronized (mlpPlayer.getLostItemsLock()) {
                            if (mlpPlayer.getLostItems().removeAll(lostItems)) {
                                itemsPane.setPage(0);
                            }
                        }

                        player.sendMessage(ColorUtils.color(MLPMessages.PLAYER_LOST_ITEMS_CLEARED.getValue()));
                        SOUNDS.get("player-lost-items-cleared").play(player);

                        this.reloadGui();
                    }));
                }
        );
    }

    private GuiItem getNextPageButton() {
        return new GuiItem(
                GUI.NEXT_PAGE_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() + 1);

                    this.reloadGui();
                }
        );
    }

    private GuiItem getPreviousPageButton() {
        return new GuiItem(
                GUI.PREVIOUS_PAGE_BUTTON.clone().build(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() - 1);

                    this.reloadGui();
                }
        );
    }
}
