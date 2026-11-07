package com.planetrealms.skyblock.crate.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.crate.CrateKey;
import com.planetrealms.skyblock.crate.CrateOpeningService;
import com.planetrealms.skyblock.crate.cmd.arg.CrateArgument;
import com.planetrealms.skyblock.crate.cmd.arg.CrateRewardArgument;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateConfigManager;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
@NotNullByDefault
public class AdminCrateCommand extends PaperUsageCommandTree {
    private final CrateConfigManager crateConfigManager = INSTANCE.getCrateConfigManager();

    public AdminCrateCommand() {
        super("admincrate");

        this.withPermission("pr.admin.command.admincrate")
                .thenNestedWithUsage(
                        new LiteralArgument("setreward"),
                        new CrateArgument(),
                        new CrateRewardArgument()
                                .executesPlayer(this::setReward)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("editreward"),
                        new CrateArgument(),
                        new CrateRewardArgument()
                                .executesPlayer(this::editReward)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new CrateArgument(),
                        new CrateRewardArgument()
                                .executesPlayer(this::giveReward)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("givekey"),
                        new CrateArgument(),
                        new EntitySelectorArgument.OnePlayer("target"),
                        new IntegerArgument("amount", 1, 4096)
                                .executes(this::giveKey)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("place"),
                        new CrateArgument()
                                .executesPlayer(this::place)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new CrateArgument()
                                .executesPlayer(this::remove)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("setshards"),
                        new CrateArgument(),
                        new EntitySelectorArgument.OnePlayer("target"),
                        new IntegerArgument("amount", 0)
                                .executes(this::setShards)
                )
                .thenNestedWithUsage(
                        new LiteralArgument("setsectionshards"),
                        new CrateArgument(),
                        new StringArgument("section"),
                        new EntitySelectorArgument.OnePlayer("target"),
                        new IntegerArgument("amount", 0)
                                .executes(this::setSectionShards)
                )
                .then(new LiteralArgument("reload")
                        .executes(this::reload)
                );
    }

    private void setReward(Player sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        final CrateReward reward = args.getUnchecked(1);
        assert crate != null && reward != null;

        final ItemStack[] contents = Arrays.stream(sender.getInventory().getStorageContents())
                .filter(item -> item != null && !item.isEmpty())
                .map(ItemStack::clone)
                .toArray(ItemStack[]::new);

        if (this.crateConfigManager.setRewardItems(crate, reward, contents)) {
            sender.sendMessage(ColorUtils.color(
                    "<green>Saved " + contents.length + " item stacks for " + crate.getId() + "/" + reward.getId() + "."
            ));
        } else {
            sender.sendMessage(ColorUtils.color("<red>Failed to save reward. Check the console."));
        }
    }

    private void editReward(Player sender, CommandArguments args) {
        final CrateReward reward = args.getUnchecked(1);
        assert reward != null;

        final @Nullable ItemStack[] contents = reward.getItems();
        if (contents == null) {
            sender.sendMessage(ColorUtils.color("<red>This reward has no saved items."));
            return;
        }

        final ItemStack[] storage = new ItemStack[sender.getInventory().getStorageContents().length];
        if (contents.length > storage.length) {
            sender.sendMessage(ColorUtils.color("<red>Reward exceeds inventory storage capacity."));
            return;
        }

        for (int i = 0; i < contents.length; i++)
            storage[i] = contents[i] == null ? null : contents[i].clone();

        sender.getInventory().setStorageContents(storage);
        sender.sendMessage(ColorUtils.color(
                "<yellow>Loaded rewards into inventory. Previous inventory contents were replaced."
        ));
    }

    private void giveReward(Player sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        final CrateReward reward = args.getUnchecked(1);
        assert crate != null && reward != null;

        final @Nullable ItemStack[] items = reward.getItems();
        if ((items == null || items.length == 0) && reward.getActions().isEmpty()) {
            sender.sendMessage(ColorUtils.color("<red>This reward has no configured items or actions."));
            return;
        }

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
        if (prPlayer == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    sender,
                    "Player data unavailable while granting crate reward"
            );
            return;
        }

        final List<ItemStack> rewardItems = new ArrayList<>();
        if (items != null)
            for (final ItemStack item : items)
                if (item != null && !item.isEmpty())
                    rewardItems.add(item.clone());

        if (!rewardItems.isEmpty())
            PlayerItemDelivery.deliver(prPlayer, rewardItems);
        CrateOpeningService.runRewardActions(prPlayer, crate, reward);
        sender.sendMessage(ColorUtils.color(
                "<green>Granted reward " + crate.getId() + "/" + reward.getId()
                        + ". Any item overflow is available via /lostitems."
        ));
    }

    private void giveKey(CommandSender sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        final Player target = args.getUnchecked(1);
        final int amount = args.getUnchecked(2);
        assert crate != null && target != null;

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
        if (prPlayer == null) {
            sender.sendMessage(ColorUtils.color("<red>Target player's data is not loaded."));
            return;
        }

        final int stackSize = Math.max(1, CrateKey.create(crate, 1).getMaxStackSize());
        final List<ItemStack> keys = new ArrayList<>();
        for (int remaining = amount; remaining > 0; remaining -= Math.min(remaining, stackSize))
            keys.add(CrateKey.create(crate, Math.min(remaining, stackSize)));

        PlayerItemDelivery.deliver(prPlayer, keys);
        sender.sendMessage(ColorUtils.color(
                "<green>Gave " + amount + " " + crate.getDisplayName() + " <green>keys to " + target.getName() + "."
        ));
        if (!sender.equals(target))
            target.sendMessage(ColorUtils.color(
                    "<green>Received " + amount + " " + crate.getDisplayName()
                            + " <green>keys. Any overflow is available in /lostitems."
            ));
    }

    private void place(Player sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        assert crate != null;

        final var location = sender.getLocation();
        final LocationData data = new LocationData(
                location.getWorld().getName(),
                (float) location.getX(),
                (float) location.getY(),
                (float) location.getZ(),
                location.getYaw(),
                location.getPitch()
        );

        final List<LocationData> locations = new ArrayList<>(crate.getLocations());
        locations.add(data);
        if (this.crateConfigManager.saveLocations(crate, locations)) {
            INSTANCE.getCrateModelManager().respawn();
            sender.sendMessage(ColorUtils.color(
                    "<green>Placed " + crate.getDisplayName() + " <green>at your location."
            ));
        } else {
            sender.sendMessage(ColorUtils.color("<red>Could not place crate. Check the console."));
        }
    }

    private void remove(Player sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        assert crate != null;

        final var here = sender.getLocation();
        final LocationData nearest = crate.getLocations().stream()
                .filter(loc -> here.getWorld().getName().equals(loc.worldName()))
                .min(Comparator.comparingDouble(loc ->
                        Math.pow(loc.x() - here.getX(), 2)
                                + Math.pow(loc.y() - here.getY(), 2)
                                + Math.pow(loc.z() - here.getZ(), 2)
                ))
                .orElse(null);

        if (nearest == null
                || Math.pow(nearest.x() - here.getX(), 2)
                        + Math.pow(nearest.y() - here.getY(), 2)
                        + Math.pow(nearest.z() - here.getZ(), 2) > 64) {
            sender.sendMessage(ColorUtils.color("<red>No matching crate model within 8 blocks."));
            return;
        }

        final List<LocationData> locations = new ArrayList<>(crate.getLocations());
        locations.remove(nearest);

        if (this.crateConfigManager.saveLocations(crate, locations)) {
            INSTANCE.getCrateModelManager().respawn();
            sender.sendMessage(ColorUtils.color(
                    "<green>Removed nearest " + crate.getDisplayName() + " <green>model."
            ));
        } else {
            sender.sendMessage(ColorUtils.color("<red>Could not remove crate. Check the console."));
        }
    }

    private void setShards(CommandSender sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        final Player target = args.getUnchecked(1);
        final int amount = args.getUnchecked(2);
        assert crate != null && target != null;

        if (!crate.getSections().isEmpty()) {
            sender.sendMessage(ColorUtils.color(
                    "<red>Use /admincrate setsectionshards <crate> <section> <player> <amount>."
            ));
            return;
        }

        final PRPlayer player = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
        if (player == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    target,
                    "Player data unavailable while setting crate shards"
            );
            return;
        }

        player.setCrateShards(crate.getId(), amount);
        INSTANCE.getCrateModelManager().refreshHolograms(target);
        sender.sendMessage(ColorUtils.color(
                "<green>Set " + target.getName() + "'s " + crate.getDisplayName()
                        + " <green>shards to " + amount + "."
        ));
    }

    private void setSectionShards(CommandSender sender, CommandArguments args) {
        final CrateConfig crate = args.getUnchecked(0);
        final String sectionId = args.getUnchecked(1);
        final Player target = args.getUnchecked(2);
        final int amount = args.getUnchecked(3);
        assert crate != null && sectionId != null && target != null;

        if (!crate.getSections().containsKey(sectionId)) {
            sender.sendMessage(ColorUtils.color("<red>Unknown crate section: " + sectionId));
            return;
        }

        final PRPlayer player = INSTANCE.getPlayerManager().getFromCache(target.getUniqueId());
        if (player == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DATA,
                    target,
                    "Player data unavailable while setting crate section shards"
            );
            return;
        }

        player.setCrateShards(crate.getSectionKey(sectionId), amount);
        INSTANCE.getCrateModelManager().refreshHolograms(target);
        sender.sendMessage(ColorUtils.color(
                "<green>Set " + target.getName() + "'s " + crate.getDisplayName()
                        + " <green>" + sectionId + " shards to " + amount + "."
        ));
    }

    private void reload(CommandSender sender, CommandArguments args) {
        this.crateConfigManager.reload();
        INSTANCE.getCrateModelManager().respawn();
        sender.sendMessage(ColorUtils.color("<green>Crate configs reloaded."));
    }
}
