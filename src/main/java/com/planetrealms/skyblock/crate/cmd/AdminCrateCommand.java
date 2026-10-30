package com.planetrealms.skyblock.crate.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.crate.cmd.arg.CrateArgument;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateConfigManager;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.InvUtils;
import org.bukkit.inventory.ItemStack;

import java.io.IOException;
import java.util.Arrays;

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
                                    if (contents == null || contents.length == 0) {
                                        sender.sendMessage(ColorUtils.color("<red>This reward has no saved items to load."));
                                        return;
                                    }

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
                                    final ItemStack[] copies = Arrays.stream(items).map(ItemStack::clone).toArray(ItemStack[]::new);
                                    if (!InvUtils.canFit(sender.getInventory(), copies)) {
                                        sender.sendMessage(ColorUtils.color("<red>Not enough room in your inventory."));
                                        return;
                                    }

                                    sender.getInventory().addItem(copies);
                                    sender.sendMessage(ColorUtils.color("<green>Gave the saved items for " + crate.id() + "/" + reward.getId() + "."));
                                })
                )
                .then(
                        new LiteralArgument("reload")
                                .executes((sender, args) -> {
                                    final boolean loaded = this.crateConfigManager.loadFilesAction();
                                    sender.sendMessage(ColorUtils.color(loaded
                                            ? "<green>Crate configs reloaded."
                                            : "<red>Some crate configs failed to load. Check the console."));
                                })
                );
    }
}
