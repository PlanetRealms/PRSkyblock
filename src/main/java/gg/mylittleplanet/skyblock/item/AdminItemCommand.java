package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.item.db.ItemTracker;
import gg.mylittleplanet.skyblock.item.db.TrackedItem;
import gg.mylittleplanet.skyblock.item.db.TrackedItemData;
import gg.mylittleplanet.skyblock.item.db.TrackedItemsDB;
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
                        .executesPlayer(this::info)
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

}