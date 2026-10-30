package com.planetrealms.skyblock.crate.cmd;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.crate.CrateKey;
import com.planetrealms.skyblock.crate.cmd.arg.CrateArgument;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateConfigManager;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminCrateCommand extends PaperUsageCommandTree {
    private final CrateConfigManager crateConfigManager = INSTANCE.getCrateConfigManager();

    public AdminCrateCommand() {
        super("admincrate");

        this.withPermission("pr.admin.command.admincrate")
                .thenNestedWithUsage(
                        new LiteralArgument("setreward"),
                        new CrateArgument(),
                        new StringArgument("reward")
                                .executesPlayer((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final String rewardId = args.getUnchecked(1);
                                    final CrateReward reward = crate.getReward(rewardId);
                                    if (reward == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Unknown reward: " + rewardId));
                                        return;
                                    }

                                    final ItemStack[] contents = Arrays.stream(sender.getInventory().getStorageContents())
                                            .filter(item -> item != null && !item.isEmpty())
                                            .map(ItemStack::clone)
                                            .toArray(ItemStack[]::new);
                                    try {
                                        this.crateConfigManager.setRewardItems(crate, reward, contents);
                                        sender.sendMessage(ColorUtils.color("<green>Saved " + contents.length
                                                + " item stacks for " + crate.id() + "/" + reward.getId() + "."));
                                    } catch (IOException exception) {
                                        sender.sendMessage(ColorUtils.color("<red>Failed to save reward: " + exception.getMessage()));
                                    }
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("editreward"),
                        new CrateArgument(),
                        new StringArgument("reward")
                                .executesPlayer((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final String rewardId = args.getUnchecked(1);
                                    final CrateReward reward = crate.getReward(rewardId);
                                    if (reward == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Unknown reward: " + rewardId));
                                        return;
                                    }

                                    final ItemStack[] contents = reward.getItems();
                                    // Only replace storage, not armor or offhand.
                                    final ItemStack[] storage = new ItemStack[sender.getInventory().getStorageContents().length];
                                    if (contents != null && contents.length > storage.length) {
                                        sender.sendMessage(ColorUtils.color("<red>Reward exceeds inventory storage capacity."));
                                        return;
                                    }

                                    if (contents != null)
                                        for (int i = 0; i < contents.length; i++)
                                            storage[i] = contents[i] == null ? null : contents[i].clone();

                                    sender.getInventory().setStorageContents(storage);
                                    sender.sendMessage(ColorUtils.color("<yellow>Loaded reward into inventory. Previous storage contents were replaced."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("give"),
                        new CrateArgument(),
                        new StringArgument("reward")
                                .executesPlayer((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final String rewardId = args.getUnchecked(1);
                                    final CrateReward reward = crate.getReward(rewardId);
                                    if (reward == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Unknown reward: " + rewardId));
                                        return;
                                    }

                                    final ItemStack[] items = reward.getItems();
                                    if (items == null || items.length == 0) {
                                        sender.sendMessage(ColorUtils.color("<red>This reward has no saved items."));
                                        return;
                                    }
                                    final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
                                    if (prPlayer == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Your player data is not loaded."));
                                        return;
                                    }

                                    PlayerItemDelivery.deliver(prPlayer, Arrays.asList(items));
                                    sender.sendMessage(ColorUtils.color("<green>Gave the saved items for " + crate.id() + "/"
                                            + reward.getId() + ". Any overflow is available via /lostitems."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("givekey"),
                        new CrateArgument(),
                        new EntitySelectorArgument.OnePlayer("target"),
                        new IntegerArgument("amount", 1, 4096)
                                .executes((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final Player target = args.getUnchecked(1);
                                    final int amount = args.getUnchecked(2);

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
                                    sender.sendMessage(ColorUtils.color("<green>Gave " + amount + " " + crate.displayName()
                                            + " <green>keys to " + target.getName() + "."));
                                    if (!sender.equals(target))
                                        target.sendMessage(ColorUtils.color("<green>Received " + amount + " " + crate.displayName()
                                                + " <green>keys. Any overflow is available in /lostitems."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("place"),
                        new CrateArgument()
                                .executesPlayer((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final var location = sender.getLocation();
                                    final LocationData data = new LocationData(
                                            location.getWorld().getName(),
                                            (float) location.getX(),
                                            (float) location.getY(),
                                            (float) location.getZ(),
                                            location.getYaw(),
                                            location.getPitch()
                                    );
                                    final List<LocationData> locations = new ArrayList<>(crate.locations());
                                    locations.add(data);
                                    try {
                                        this.crateConfigManager.saveLocations(crate, locations);
                                        INSTANCE.getCrateModelManager().reload();
                                        sender.sendMessage(ColorUtils.color("<green>Placed " + crate.displayName() + " <green>at your location."));
                                    } catch (IOException exception) {
                                        sender.sendMessage(ColorUtils.color("<red>Could not place crate: " + exception.getMessage()));
                                    }
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("remove"),
                        new CrateArgument()
                                .executesPlayer((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final var here = sender.getLocation();
                                    final LocationData nearest = crate.locations().stream()
                                            .filter(loc -> here.getWorld().getName().equals(loc.worldName()))
                                            .min(Comparator.comparingDouble(loc ->
                                                    Math.pow(loc.x() - here.getX(), 2)
                                                    + Math.pow(loc.y() - here.getY(), 2)
                                                    + Math.pow(loc.z() - here.getZ(), 2)))
                                            .orElse(null);
                                    if (nearest == null || Math.pow(nearest.x() - here.getX(), 2)
                                            + Math.pow(nearest.y() - here.getY(), 2)
                                            + Math.pow(nearest.z() - here.getZ(), 2) > 64) {
                                        sender.sendMessage(ColorUtils.color("<red>No matching crate model within 8 blocks."));
                                        return;
                                    }

                                    final List<LocationData> locations = new ArrayList<>(crate.locations());
                                    locations.remove(nearest);
                                    try {
                                        this.crateConfigManager.saveLocations(crate, locations);
                                        INSTANCE.getCrateModelManager().reload();
                                        sender.sendMessage(ColorUtils.color("<green>Removed nearest " + crate.displayName() + " <green>model."));
                                    } catch (IOException exception) {
                                        sender.sendMessage(ColorUtils.color("<red>Could not remove crate: " + exception.getMessage()));
                                    }
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("setshards"),
                        new CrateArgument(),
                        new IntegerArgument("amount", 0)
                                .executesPlayer((sender, args) -> {
                                    final CrateConfig crate = args.getUnchecked(0);
                                    final int amount = args.getUnchecked(1);
                                    final var player = INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
                                    if (player != null) {
                                        player.setCrateShards(crate.id(), amount);
                                        sender.sendMessage(ColorUtils.color("<green>Set " + crate.displayName() + " <green>shards to " + amount));
                                    }
                                })
                )
                .then(
                        new LiteralArgument("reload")
                                .executes((sender, args) -> {
                                    final boolean loaded = this.crateConfigManager.loadFilesAction();
                                    INSTANCE.getCrateModelManager().reload();
                                    sender.sendMessage(ColorUtils.color(loaded
                                            ? "<green>Crate configs reloaded."
                                            : "<red>Some crate configs failed to load. Check the console."));
                                })
                );
    }
}
