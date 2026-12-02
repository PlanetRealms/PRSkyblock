package com.planetrealms.skyblock.player.lost_items;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.gui.pane.PaginatedMaskPane;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlayerLostItemsGUI extends ConfigChestGUI {
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();

    private final PlayerLostItemsGUIConfig lostItemsConfig;
    private final PaginatedMaskPane itemsPane;
    private final StaticPane optionsPane;
    private final PRPlayer prPlayer;
    private List<LostItem> lostItems;

    public PlayerLostItemsGUI(@NotNull PRPlayer prPlayer) {
        super("player_lost_items");

        this.prPlayer = prPlayer;
        this.lostItemsConfig = (PlayerLostItemsGUIConfig) super.config;
        this.itemsPane = new PaginatedMaskPane(9, this.getRows(), Pane.Priority.NORMAL);
        this.optionsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);

        this.addPane(Slot.fromIndex(0), this.itemsPane);
        this.addPane(Slot.fromIndex(0), this.optionsPane);

        filterLostItems(prPlayer);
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

    private static void filterLostItems(PRPlayer player) {
        player.filterLostItems();
    }

    @Override
    protected void fill() {
        this.lostItems = List.copyOf(this.prPlayer.getLostItems());

        final int currentPage = this.itemsPane.getPage();
        this.itemsPane.clear();
        this.itemsPane.populateWithGuiItems(
                this.lostItems.stream()
                        .map(this::getItemGuiButton)
                        .toList(),
                this.mask
        );

        if (this.itemsPane.getPages() == 0) {
            this.itemsPane.addPane(0, Slot.fromIndex(0), new OutlinePane(9, this.getRows()));
            this.itemsPane.setPage(0);
        } else {
            this.itemsPane.setPage(Math.min(currentPage, this.itemsPane.getPages() - 1));
        }

        this.optionsPane.clear();
        this.setButton(this.optionsPane, "clear", new TagResolver[0], event -> {
            final HumanEntity player = event.getWhoClicked();

            if (!event.isShiftClick()) {
                player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_SHIFT_CLICK_TO_CLEAR.get()));
                SOUNDS.get("player-lost-items-shift-click-to-clear").play(player);
                return;
            }

            if (this.lostItems.isEmpty()) {
                player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_ALREADY_EMPTY.get()));
                SOUNDS.get("player-lost-items-already-empty").play(player);
                return;
            }

            TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
                if (this.prPlayer.getLostItems().removeAll(this.lostItems))
                    this.itemsPane.setPage(0);

                player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_CLEARED.get()));
                SOUNDS.get("player-lost-items-cleared").play(player);

                this.reloadGui();
            }));
        });

        this.drawPageButtons(this.itemsPane, this.optionsPane);
    }

    private GuiItem getItemGuiButton(LostItem lostItem) {
        final TagResolver.Single expiryPlaceholder = Placeholder.parsed(
                "expiry_time",
                TimeUtils.formatTime((lostItem.expiresAt().getTime() - System.currentTimeMillis()) / 1000)
        );
        return GuiButton.of(new ItemBuilder(lostItem.itemStack())
                        .appendLore(
                                this.lostItemsConfig.getItemLore().stream()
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

                            if (this.prPlayer.getLostItems().remove(lostItem)) {
                                player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_DELETED.get()));
                                SOUNDS.get("player-lost-items-deleted").play(player);
                            }

                            this.reloadGui();
                        }));
                    } else if (event.isLeftClick()) {
                        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
                            if (!this.prPlayer.getLostItems().contains(lostItem))
                                return;

                            if (!InvUtils.canFit(player.getInventory(), lostItem.itemStack())) {
                                player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_TAKE_INV_FULL.get()));
                                SOUNDS.get("player-lost-items-take-inv-full").play(player);
                                return;
                            }

                            if (this.prPlayer.getLostItems().remove(lostItem)) {
                                player.getInventory().addItem(lostItem.itemStack());
                                player.sendMessage(ColorUtils.color(PRMessages.PLAYER_LOST_ITEMS_TAKE_SUCCESS.get()));
                                SOUNDS.get("player-lost-items-take-success").play(player);
                            }

                            this.reloadGui();
                        }));
                    }
                }
        );
    }

    private void reloadGui() {
        TASK_SCHEDULER.schedule(Tasks.sync(INSTANCE, ctx -> {
            filterLostItems(this.prPlayer);
            this.updateDefaults();
        }));
    }
}
