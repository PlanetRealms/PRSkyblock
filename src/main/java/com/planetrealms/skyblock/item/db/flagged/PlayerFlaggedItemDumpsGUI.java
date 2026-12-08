package com.planetrealms.skyblock.item.db.flagged;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.IF.pane.PaginatedPane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.item.db.TrackedItemStatus;
import com.planetrealms.skyblock.item.db.TrackedItemsDB;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.builder.ItemBuilder;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.InvUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * A GUI that displays a player's flagged item dumps and allows an admin to return items to the player.
 */
public final class PlayerFlaggedItemDumpsGUI extends ChestGui {
    private final PaginatedPane paginatedPane;
    private final StaticPane staticPane;

    private final PRSkyblock plugin;
    private final Player returnPlayer;
    private final List<FlaggedItemDump> dumps;
    private final Set<ObjectId> pendingRecoveries = new HashSet<>();
    private final FlaggedItemDumpsDB itemDumpsDB;
    private final TrackedItemsDB trackedItemsDB;
    private final TaskScheduler taskScheduler;

    /**
     * Creates a new GUI for the given player and their flagged item dumps.
     *
     * @param plugin       The plugin instance.
     * @param returnPlayer The player to return items to.
     * @param dumps        The list of flagged item dumps to display.
     */
    public PlayerFlaggedItemDumpsGUI(@NotNull PRSkyblock plugin, @NotNull Player returnPlayer, @NotNull List<@NotNull FlaggedItemDump> dumps) {
        super(6, ComponentHolder.of(ColorUtils.color("Flagged for " + returnPlayer.getName())));

        this.paginatedPane = new PaginatedPane(9, this.getRows() - 1);
        this.staticPane = new StaticPane(9, 1);

        this.plugin = plugin;
        this.returnPlayer = returnPlayer;
        this.dumps = new ArrayList<>(dumps);
        this.itemDumpsDB = plugin.getItemTracker().getFlaggedItemDumpsDB();
        this.trackedItemsDB = plugin.getItemTracker().getTrackedItemsDB();
        this.taskScheduler = plugin.getTaskScheduler();

        this.setOnGlobalClick(event -> event.setCancelled(true));
        this.initStaticPane();
        this.addPane(Slot.fromIndex(0), this.paginatedPane);
        this.addPane(Slot.fromXY(0, this.getRows() - 1), this.staticPane);
        this.refreshItems();
    }

    private void initStaticPane() {
        this.staticPane.addItem(
                GuiButton.of(
                        new ItemBuilder(Material.ARROW)
                                .displayName(Component.text("Previous page", NamedTextColor.RED))
                                .hideFlags(),
                        _ -> {
                            if (this.paginatedPane.getPage() > 0) {
                                this.paginatedPane.setPage(this.paginatedPane.getPage() - 1);
                                this.update();
                            }
                        }
                ),
                Slot.fromXY(3, 0)
        );

        this.staticPane.addItem(
                GuiButton.of(
                        new ItemBuilder(Material.ARROW)
                                .displayName(Component.text("Next page", NamedTextColor.GREEN))
                                .hideFlags(),
                        _ -> {
                            if (this.paginatedPane.getPage() < this.paginatedPane.getPages() - 1) {
                                this.paginatedPane.setPage(this.paginatedPane.getPage() + 1);
                                this.update();
                            }
                        }
                ),
                Slot.fromXY(5, 0)
        );
    }

    private void refreshItems() {
        this.paginatedPane.clear();

        this.paginatedPane.populateWithGuiItems(
                this.dumps.stream()
                        .map(dump -> new GuiItem(
                                new ItemBuilder(dump.getItemStack())
                                        .appendLoreLine(
                                                Component.empty(),
                                                Component.text("Dump ID: " + dump.getId(), NamedTextColor.GRAY),
                                                Component.text("Created: " + DateFormat.getDateTimeInstance().format(dump.getRemovedAt()), NamedTextColor.GRAY),
                                                Component.text("Reason: " + dump.getReason(), NamedTextColor.GRAY),
                                                Component.empty(),
                                                Component.text("Click to give this item back to the player", NamedTextColor.YELLOW)
                                        )
                                        .hideFlags()
                                        .build(),
                                event -> {
                                    final HumanEntity viewer = event.getWhoClicked();
                                    if (!InvUtils.canFit(returnPlayer.getInventory(), dump.getItemStack())) {
                                        viewer.sendMessage(ColorUtils.color(
                                                "<red>Player <player> does not have enough space in their inventory to receive this item.",
                                                Placeholder.parsed("player", returnPlayer.getName())
                                        ));
                                        return;
                                    }

                                    final PRPlayer recipient = plugin.getPlayerManager().get(returnPlayer);
                                    if (recipient == null) {
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.PLAYER_DATA,
                                                returnPlayer,
                                                "Player data unavailable during flagged item recovery"
                                        );
                                        return;
                                    }

                                    if (!this.pendingRecoveries.add(dump.getId()))
                                        return;

                                    this.dumps.remove(dump);
                                    this.refreshItems();
                                    this.update();

                                    taskScheduler.schedule(Tasks.async(plugin, _ -> {
                                        final boolean deleted;
                                        try {
                                            deleted = itemDumpsDB.deleteSync(dump);
                                            if (deleted) {
                                                trackedItemsDB.updateStatusSync(dump.getTrackedItemId(), TrackedItemStatus.ACTIVE);
                                            }
                                        } catch (Exception ex) {
                                            DEBUG_LOGGER.error(
                                                    DebugSourceImpl.ITEM_DB,
                                                    returnPlayer,
                                                    "Failed to recover flagged item dump " + dump.getId(),
                                                    ex
                                            );
                                            taskScheduler.schedule(Tasks.sync(plugin, _ -> {
                                                this.pendingRecoveries.remove(dump.getId());
                                                this.dumps.add(dump);
                                                this.refreshItems();
                                                this.update();
                                                viewer.sendMessage(ColorUtils.color("<red>Failed to recover flagged item. Please try again."));
                                            }));
                                            return;
                                        }

                                        taskScheduler.schedule(Tasks.sync(plugin, _ -> {
                                            this.pendingRecoveries.remove(dump.getId());
                                            if (!deleted) {
                                                viewer.sendMessage(ColorUtils.color("<red>This flagged item was already recovered."));
                                                return;
                                            }

                                            PlayerItemDelivery.deliver(recipient, List.of(dump.getItemStack()));
                                            viewer.sendMessage(ColorUtils.color(
                                                    "<green>Item returned to player <player> and removed from the database.",
                                                    Placeholder.parsed("player", returnPlayer.getName())
                                            ));
                                        }));
                                    }));
                                }
                        ))
                        .toList()
        );

        if (this.paginatedPane.getPages() > 0 && this.paginatedPane.getPage() >= this.paginatedPane.getPages()) {
            this.paginatedPane.setPage(this.paginatedPane.getPages() - 1);
        }
    }
}
