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
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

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
                .thenNestedWithUsage(
                        new LiteralArgument("info")
                                .executesPlayer(this::info)
                );
    }
    private void info(Player sender, CommandArguments args) {
        ItemStack item = sender.getInventory().getItemInMainHand();

        if (item == null || item.getType().isAir()) {
            sender.sendMessage(ColorUtils.color("&cYou must be holding an item!"));
            return;
        }

        // Read tracking data from the item (local read, no DB call)
        Optional<TrackedItemData> dataOpt = itemTracker.readTrackedItemData(item);

        if (dataOpt.isEmpty()) {
            sender.sendMessage(ColorUtils.color("&cThis item is not tracked."));
            sender.sendMessage(ColorUtils.color("&7(Only custom items created through trackItem() have tracking data)"));
            return;
        }

        TrackedItemData data = dataOpt.get();
        ObjectId itemId = data.id();

        sender.sendMessage(ColorUtils.color("&e&l━━━━━━━━━ Item Tracking Info ━━━━━━━━━"));
        sender.sendMessage(ColorUtils.color("&6ObjectId: &f" + itemId.toHexString()));
        sender.sendMessage(ColorUtils.color("&6Sequence #: &f#" + data.sequenceNumber()));

        // Fetch full record from database (async to avoid blocking)
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            TrackedItem record = trackedItemsDB.findById(itemId);

            if (record == null) {
                sender.sendMessage(ColorUtils.color("&cDatabase record not found!"));
                sender.sendMessage(ColorUtils.color("&7This item may be forged or the database is out of sync."));
            } else {
                String ownerName = playerManager.getPlayerNameById(record.getOriginalOwnerId());
                String timeString = DateTimeFormatter.ofPattern("MMM d, yyyy 'at' HH:mm:ss")
                        .format(Instant.ofEpochMilli(record.getCreatedAt().getTime())
                                .atZone(ZoneId.systemDefault())
                        );

                sender.sendMessage(ColorUtils.color("&6Item Type: &f" + record.getItemId()));
                sender.sendMessage(ColorUtils.color("&6Original Owner: &f" +
                        (ownerName != null ? ownerName : record.getOriginalOwnerId().toString())));
                sender.sendMessage(ColorUtils.color("&6Status: &f" + record.getStatus().name()));
                sender.sendMessage(ColorUtils.color("&6Created: &f" + timeString));
            }

            sender.sendMessage(ColorUtils.color("&e&l━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"));
        }));
    }
}