package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.item.db.*;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminItemCommand extends PaperUsageCommandTree {

    private final ItemTracker itemTracker = INSTANCE.getItemTracker();
    private final TrackedItemsDB trackedItemsDB = itemTracker.getTrackedItemsDB();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminItemCommand() {
        super("adminitem");
        this.withPermission("mlp.admin.command.adminitem")
                .then(new LiteralArgument("info")
                        .executesPlayer(this::info))
                .thenNested(
                        new LiteralArgument("blacklist"),
                        new LiteralArgument("add"),
                        new StringArgument("itemId")
                                .executesPlayer(this::blacklistAdd)
                )
                .thenNested(
                        new LiteralArgument("blacklist"),
                        new LiteralArgument("remove"),
                        new StringArgument("itemId")
                                .executesPlayer(this::blacklistRemove)
                )
                .thenNested(
                        new LiteralArgument("blacklist"),
                        new LiteralArgument("list")
                                .executesPlayer(this::blacklistList)
                )
                .thenNested(
                        new LiteralArgument("sequence"),
                        new StringArgument("itemId")
                                .executesPlayer(this::sequenceInfo)
                );
    }


    private void info(Player sender, CommandArguments args) {
        final ItemStack item = sender.getInventory().getItemInMainHand();

        if (item.getType().isAir()) {
            sender.sendMessage(ColorUtils.color("<red>You must be holding an item!"));
            return;
        }

        final TrackedItemData data = itemTracker.readTrackedItemData(item);

        if (data == null) {
            sender.sendMessage(ColorUtils.color(
                    "<red>This item is not tracked.<newline><gray>(Only certain custom items have tracking data)"
            ));
            return;
        }

        final ObjectId itemId = data.id();

        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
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
                        Placeholder.parsed("sequence", String.valueOf(data.sequenceNumber()))
                ));
            } else {
                final String ownerName = playerManager.getPlayerNameById(record.getOriginalOwnerId());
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
                        Placeholder.parsed("sequence", String.valueOf(data.sequenceNumber())),
                        Placeholder.parsed("item_type", record.getItemId()),
                        Placeholder.parsed("owner", ownerName != null ? ownerName : "Unknown"),
                        Placeholder.parsed("status", record.getStatus().name()),
                        Placeholder.parsed("created", timeString)
                ));
            }
        }));
    }

    private void blacklistAdd(Player sender, CommandArguments args) {
        final String itemId = args.getUnchecked(0);
        final long updated = trackedItemsDB.datastore.find(TrackedItem.class)
                .filter(Filters.eq("itemId", itemId))
                .count();
        if (updated == 0) {
            sender.sendMessage(ColorUtils.color("&cNo tracked items found for itemId: " + itemId));
            return;
        }
        trackedItemsDB.datastore.find(TrackedItem.class)
                .filter(Filters.eq("itemId", itemId))
                .forEach(item -> trackedItemsDB.updateStatus(item.getId(), TrackedItemStatus.BLACKLISTED));
        sender.sendMessage(ColorUtils.color("&aBlacklisted " + updated + " items of type " + itemId + ". They will be auto-removed on next scan."));
    }

    private void blacklistRemove(Player sender, CommandArguments args) {
        final String itemId = args.getUnchecked(0);
        final long updated = trackedItemsDB.datastore.find(TrackedItem.class)
                .filter(Filters.eq("itemId", itemId), Filters.eq("status", TrackedItemStatus.BLACKLISTED))
                .count();
        if (updated == 0) {
            sender.sendMessage(ColorUtils.color("&cNo blacklisted items found for itemId: " + itemId));
            return;
        }
        trackedItemsDB.datastore.find(TrackedItem.class)
                .filter(Filters.eq("itemId", itemId), Filters.eq("status", TrackedItemStatus.BLACKLISTED))
                .forEach(item -> trackedItemsDB.updateStatus(item.getId(), TrackedItemStatus.ACTIVE));
        sender.sendMessage(ColorUtils.color("&aUn-blacklisted " + updated + " items of type " + itemId));
    }

    private void blacklistList(Player sender, CommandArguments args) {
        // Simple list of blacklisted item types with counts
        StringBuilder msg = new StringBuilder("&6Blacklisted Item Types:\n");
        trackedItemsDB.datastore.find(TrackedItem.class)
                .filter(Filters.eq("status", TrackedItemStatus.BLACKLISTED))
                .iterator()
                .forEachRemaining(item -> msg.append("&e- ").append(item.getItemId()).append(" (").append(item.getSequenceNumber()).append(")\n"));
        sender.sendMessage(ColorUtils.color(msg.toString()));
    }

    private void sequenceInfo(Player sender, CommandArguments args) {
        final String itemId = args.getUnchecked(0);
        final ItemSequenceCounter counter = trackedItemsDB.datastore.find(ItemSequenceCounter.class)
                .filter(Filters.eq("id", itemId))
                .first();
        final long nextSeq = trackedItemsDB.getNextSequence(itemId);
        sender.sendMessage(ColorUtils.color("&6Next sequence for " + itemId + ": &e" + nextSeq +
                (counter != null ? " (current value: " + counter.getValue() + ")" : " (no counter yet)")));
    }
}