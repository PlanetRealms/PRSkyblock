package com.planetrealms.skyblock.item;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.GreedyStringArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.item.db.*;
import com.planetrealms.skyblock.item.db.flagged.FlaggedItemDump;
import com.planetrealms.skyblock.item.db.flagged.FlaggedItemDumpsDB;
import com.planetrealms.skyblock.item.db.flagged.PlayerFlaggedItemDumpsGUI;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRCommand
public class AdminItemCommand extends PaperUsageCommandTree {
    private final ItemTracker itemTracker = INSTANCE.getItemTracker();
    private final TrackedItemsDB trackedItemsDB = itemTracker.getTrackedItemsDB();
    private final FlaggedItemDumpsDB flaggedItemsDB = itemTracker.getFlaggedItemDumpsDB();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminItemCommand() {
        super("adminitem");
        this.withPermission("pr.admin.command.adminitem")
                .then(new LiteralArgument("info")
                        .executesPlayer(this::info))
                .thenNested(
                        new LiteralArgument("blacklist"),
                        new LiteralArgument("add"),
                        new StringArgument("itemId")
                                .executes(this::blacklistAdd)
                )
                .thenNested(
                        new LiteralArgument("blacklist"),
                        new LiteralArgument("remove"),
                        new StringArgument("itemId")
                                .executes(this::blacklistRemove)
                )
                .thenNested(
                        new LiteralArgument("blacklist"),
                        new LiteralArgument("list")
                                .executes(this::blacklistList)
                )
                .thenNested(
                        new LiteralArgument("sequence"),
                        new StringArgument("itemId")
                                .executes(this::sequenceInfo)
                )
                .thenNested(
                        new LiteralArgument("items"),
                        new LiteralArgument("list")
                                .executes(this::itemsList)
                )
                .thenNested(
                        new LiteralArgument("flagged"),
                        new LiteralArgument("recover"),
                        new EntitySelectorArgument.OnePlayer("player"),
                        new GreedyStringArgument("dumpId")
                                .executes(this::recoverFlaggedItemForPlayer)
                )
                .thenNested(
                        new LiteralArgument("flagged"),
                        new LiteralArgument("gui"),
                        new EntitySelectorArgument.OnePlayer("player")
                                .executesPlayer(this::flaggedItemsForPlayer)
                );
    }


    private void info(Player sender, CommandArguments args) {
        final ItemStack item = sender.getInventory().getItemInMainHand().clone();

        if (item.getType().isAir()) {
            sender.sendMessage(ColorUtils.color("<red>You must be holding an item!"));
            return;
        }

        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final TrackedItemData data = itemTracker.readTrackedItemData(item);

            if (data == null) {
                sender.sendMessage(ColorUtils.color(
                        "<red>This item is not tracked.<newline><gray>(Only certain custom items have tracking data)"
                ));
                return;
            }

            final ObjectId itemId = data.getId();

            final TrackedItem record = trackedItemsDB.findById(itemId);

            String msg;
            if (record == null) {
                msg = "<gold>━━━━━━━━━ Item Tracking Info ━━━━━━━━━<newline>"
                        + "<gold>ObjectId: <white><object_id><newline>"
                        + "<gold>Sequence #: <white>#<sequence><newline>"
                        + "<red>Database record not found!<newline>"
                        + "<gray>This item may be forged or the database is out of sync.<newline>"
                        + "<gold>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";
                sender.sendMessage(ColorUtils.color(
                        msg,
                        Placeholder.parsed("object_id", itemId.toHexString()),
                        Placeholder.parsed("sequence", String.valueOf(data.getSequenceNumber()))
                ));
            } else {
                final String ownerName = playerManager.getPlayerNameByIdSafe(record.getOriginalOwnerId());
                final String timeString = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm:ss")
                        .format(Instant.ofEpochMilli(record.getCreatedAt().getTime())
                                .atZone(ZoneId.systemDefault())
                        );

                msg = "<gold>━━━━━━━━━ Item Tracking Info ━━━━━━━━━<newline>"
                        + "<gold>ObjectId: <white><object_id><newline>"
                        + "<gold>Sequence #: <white>#<sequence><newline>"
                        + "<gold>Item Type: <white><item_type><newline>"
                        + "<gold>Original Owner: <white><owner><newline>"
                        + "<gold>Status: <white><status><newline>"
                        + "<gold>Created: <white><created><newline>"
                        + "<gold>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━";
                sender.sendMessage(ColorUtils.color(
                        msg,
                        Placeholder.parsed("object_id", itemId.toHexString()),
                        Placeholder.parsed("sequence", String.valueOf(data.getSequenceNumber())),
                        Placeholder.parsed("item_type", record.getItemId()),
                        Placeholder.parsed("owner", ownerName),
                        Placeholder.parsed("status", record.getStatus().name()),
                        Placeholder.parsed("created", timeString)
                ));
            }
        }));
    }

    private void blacklistAdd(CommandSender sender, CommandArguments args) {
        final String itemId = args.getUnchecked(0);
        assert itemId != null;
        
        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final long sequence = trackedItemsDB.getCurrentSequence(itemId);
            if (sequence == 0) {
                sender.sendMessage(ColorUtils.color(
                        "<red>No tracked items found for itemId: <item_id>",
                        Placeholder.parsed("item_id", itemId)
                ));
                return;
            }
            trackedItemsDB.updateStatusSync(itemId, TrackedItemStatus.BLACKLISTED);
            sender.sendMessage(ColorUtils.color(
                    "<green>Blacklisted <sequence> items of type <item_id>. They will be auto-removed on next scan.",
                    Placeholder.parsed("sequence", String.valueOf(sequence)),
                    Placeholder.parsed("item_id", itemId)
            ));
        }));
    }

    private void blacklistRemove(CommandSender sender, CommandArguments args) {
        final String itemId = args.getUnchecked(0);
        assert itemId != null;
        
        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final long count = trackedItemsDB.findSync(
                            Filters.eq("itemId", itemId),
                            Filters.eq("status", TrackedItemStatus.BLACKLISTED)
                    )
                    .count();
            if (count == 0) {
                sender.sendMessage(ColorUtils.color(
                        "<red>No blacklisted items found for itemId: <item_id>",
                        Placeholder.parsed("item_id", itemId)
                ));
                return;
            }
            trackedItemsDB.findSync(
                            Filters.eq("itemId", itemId),
                            Filters.eq("status", TrackedItemStatus.BLACKLISTED)
                    )
                    .forEach(item -> trackedItemsDB.updateStatusSync(item.getId(), TrackedItemStatus.ACTIVE));

            sender.sendMessage(ColorUtils.color("<green>Un-blacklisted <count> items of type <item_id>.",
                    Placeholder.parsed("count", String.valueOf(count)),
                    Placeholder.parsed("item_id", itemId)
            ));
        }));
    }

    private void blacklistList(CommandSender sender, CommandArguments args) {
        // Simple list of blacklisted item types with counts
        final StringBuilder msg = new StringBuilder("<gold>Blacklisted Item Types:<newline>");
        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            trackedItemsDB.findWithStatusSync(TrackedItemStatus.BLACKLISTED)
                    .forEach(item -> msg.append("<yellow>- ").append(item.getItemId()).append(" (").append(item.getSequenceNumber()).append(")<newline>"));
            sender.sendMessage(ColorUtils.color(msg.toString()));
        }));
    }

    private void sequenceInfo(CommandSender sender, CommandArguments args) {
        final String itemId = args.getUnchecked(0);
        assert itemId != null;
        
        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final long currSeq = trackedItemsDB.getCurrentSequence(itemId);
            final long nextSeq = currSeq + 1;
            sender.sendMessage(ColorUtils.color("&6Next sequence for " + itemId + ": &e" + nextSeq + (
                    currSeq != 0
                            ? " (current value: " + currSeq + ")"
                            : " (no counter yet)"

            )));
        }));
    }

    private void itemsList(CommandSender sender, CommandArguments args) {
        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final List<String> itemIds = trackedItemsDB.getActiveItemIdsSync();
            if (itemIds.isEmpty()) {
                sender.sendMessage(ColorUtils.color("<red>No active item IDs found in the database."));
                return;
            }

            final StringBuilder msg = new StringBuilder("<gold>Active Item IDs (<white>")
                    .append(itemIds.size())
                    .append("</white>)<newline>");
            for (String id : itemIds)
                msg.append("<yellow>- ").append(id).append("<newline>");

            sender.sendMessage(ColorUtils.color(msg.toString()));
        }));
    }

    private void recoverFlaggedItemForPlayer(CommandSender sender, CommandArguments args) {
        final Player player = args.getUnchecked(0);
        final String dumpId = args.getUnchecked(1);
        assert player != null && dumpId != null;

        final PRPlayer recipient = this.playerManager.get(player);
        if (recipient == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    player,
                    "Player data unavailable during flagged item recovery"
            );
            return;
        }

        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final FlaggedItemDump flaggedItem = flaggedItemsDB.findByDumpIdSync(new ObjectId(dumpId));
            if (flaggedItem == null) {
                sender.sendMessage(ColorUtils.color(
                        "<red>No flagged item found for dumpId: <dump_id>",
                        Placeholder.parsed("dump_id", dumpId)
                ));
                return;
            }

            if (!flaggedItemsDB.deleteSync(flaggedItem)) {
                sender.sendMessage(ColorUtils.color(
                        "<red>Flagged item <dump_id> was already recovered.",
                        Placeholder.parsed("dump_id", dumpId)
                ));
                return;
            }
            trackedItemsDB.updateStatusSync(flaggedItem.getTrackedItemId(), TrackedItemStatus.ACTIVE);

            taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                PlayerItemDelivery.deliver(recipient, List.of(flaggedItem.getItemStack()));
                sender.sendMessage(ColorUtils.color(
                        "<green>Recovered flagged item <dump_id> to player <player_name>'s inventory.",
                        Placeholder.parsed("dump_id", dumpId),
                        Placeholder.parsed("player_name", player.getName())
                ));
            }));
        }));
    }

    private void flaggedItemsForPlayer(Player sender, CommandArguments args) {
        final Player player = args.getUnchecked(0);
        assert player != null;

        taskScheduler.schedule(Tasks.async(INSTANCE, _ -> {
            final List<FlaggedItemDump> flaggedItems = flaggedItemsDB.findPlayerDumpsSync(player.getUniqueId());

            taskScheduler.schedule(Tasks.sync(INSTANCE, _ ->
                    new PlayerFlaggedItemDumpsGUI(INSTANCE, player, flaggedItems).show(sender)
            ));
        }));
    }
}