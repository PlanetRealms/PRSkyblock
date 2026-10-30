package com.planetrealms.skyblock.player.lost_items;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.IF.pane.PaginatedPane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerLostItemsConfig.GUI;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerLostItemsGUI extends ChestGui {
    private PaginatedPane itemsPane;
    private StaticPane pageNavigationPane;
    private StaticPane clearButtonPane;

    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    private final PRPlayer prPlayer;
    private List<LostItem> lostItems;

    public PlayerLostItemsGUI(@NotNull PRPlayer prPlayer) {
        super(
                getRows(filterLostItems(prPlayer).size()),
                ComponentHolder.of(ColorUtils.color(GUI.TITLE.get()))
        );

        this.prPlayer = prPlayer;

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

    private static List<LostItem> filterLostItems(PRPlayer player) {
        player.filterLostItems();
        return new ArrayList<>(player.getLostItems());
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.getPanes().clear();

        this.lostItems = List.copyOf(prPlayer.getLostItems());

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

    private GuiItem getItemGuiButton(LostItem lostItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed(
                "expiry_time",
                TimeUtils.formatTime((lostItem.expiresAt().getTime() - System.currentTimeMillis()) / 1000)
        );
        return GuiButton.of(new ItemBuilder(lostItem.itemStack())
                        .appendLore(
                                GUI.ITEM_APPEND_LORE.get().stream()
                                        .map(str -> ColorUtils.color(
                                                str,
                                                expiryPlaceholder
                                        ))
                                        .toList()
                        ),
                event -> {
                    event.setCancelled(true);
                    final HumanEntity player = event.getWhoClicked();

                    if (lostItem.isExpired()) {
                        player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_EXPIRED.get()));
                        SOUNDS.get("player-lost-items-expired").play(player);

                        this.reloadGui();
                        return;
                    }

                    // delete item
                    if (event.isRightClick()) {
                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {

                            synchronized (prPlayer.getLostItemsLock()) {
                                prPlayer.getLostItems().remove(lostItem);
                            }

                            player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_DELETED.get()));
                            SOUNDS.get("player-lost-items-deleted").play(player);

                            this.reloadGui();
                        }));
                    } else if (event.isLeftClick()) {
                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
                            synchronized (prPlayer.getLostItemsLock()) {
                                if (!prPlayer.getLostItems().contains(lostItem))
                                    return;

                                if (!InvUtils.canFit(player.getInventory(), lostItem.itemStack())) {
                                    player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_TAKE_INV_FULL.get()));
                                    SOUNDS.get("player-lost-items-take-inv-full").play(player);
                                    return;
                                }

                                if (prPlayer.getLostItems().remove(lostItem)) {
                                    player.getInventory().addItem(lostItem.itemStack());
                                    player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_TAKE_SUCCESS.get()));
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
            filterLostItems(prPlayer);
            this.initialize();
            this.update();
        }));
    }

    private GuiItem getClearButton() {
        return GuiButton.of(GUI.CLEAR_BUTTON.get().builder(),
                event -> {
                    event.setCancelled(true);

                    final HumanEntity player = event.getWhoClicked();

                    if (!event.isShiftClick()) {
                        player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_SHIFT_CLICK_TO_CLEAR.get()));
                        SOUNDS.get("player-lost-items-shift-click-to-clear").play(player);
                        return;
                    }

                    if (lostItems.isEmpty()) {
                        player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_ALREADY_EMPTY.get()));
                        SOUNDS.get("player-lost-items-already-empty").play(player);
                        return;
                    }

                    TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
                        synchronized (prPlayer.getLostItemsLock()) {
                            if (prPlayer.getLostItems().removeAll(lostItems)) {
                                itemsPane.setPage(0);
                            }
                        }

                        player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_CLEARED.get()));
                        SOUNDS.get("player-lost-items-cleared").play(player);

                        this.reloadGui();
                    }));
                }
        );
    }

    private GuiItem getNextPageButton() {
        return GuiButton.of(
                GUI.NEXT_PAGE_BUTTON.get().builder(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() + 1);

                    this.reloadGui();
                }
        );
    }

    private GuiItem getPreviousPageButton() {
        return GuiButton.of(
                GUI.PREVIOUS_PAGE_BUTTON.get().builder(),
                event -> {
                    event.setCancelled(true);
                    itemsPane.setPage(itemsPane.getPage() - 1);

                    this.reloadGui();
                }
        );
    }
}
