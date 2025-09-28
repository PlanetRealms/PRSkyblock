package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.MultiLiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Arrays;

@MLPCommand
public class RepairCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    public RepairCommand() {
        super("repair");

        this.withPermission("mlp.command.repair")
                .withAliases("fix")
                .executesPlayer((sender, args) -> {
                    final String type = args.getOrDefaultUnchecked(0, "hand");
                    switch (type) {
                        case "hand" -> {
                            final ItemStack itemStack = !sender.getInventory().getItemInMainHand().isEmpty()
                                    ? sender.getInventory().getItemInMainHand()
                                    : sender.getInventory().getItemInOffHand();

                            if (itemStack.isEmpty()) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR_HAND_NO_ITEM.get()));
                                sounds.get("player-repair-hand-no-setDisplayItem").play(sender);
                                return;
                            }

                            this.repairItem(itemStack);
                        }
                        case "all" -> Arrays.stream(sender.getInventory().getContents())
                                .forEach(this::repairItem);
                    }

                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR.get()));
                    sounds.get("player-repair").play(sender);
                })
                .then(new MultiLiteralArgument("setDisplayItem", "hand", "all")
                        .executesPlayer((sender, args) -> {
                            final String type = args.getOrDefaultUnchecked(0, "hand");
                            switch (type) {
                                case "hand" -> {
                                    final ItemStack itemStack = !sender.getInventory().getItemInMainHand().isEmpty()
                                            ? sender.getInventory().getItemInMainHand()
                                            : sender.getInventory().getItemInOffHand();

                                    if (itemStack.isEmpty()) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR_HAND_NO_ITEM.get()));
                                        sounds.get("player-repair-hand-no-setDisplayItem").play(sender);
                                        return;
                                    }

                                    this.repairItem(itemStack);
                                }
                                case "all" -> Arrays.stream(sender.getInventory().getContents())
                                        .forEach(this::repairItem);
                            }

                            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR.get()));
                            sounds.get("player-repair").play(sender);
                        })
                )
                .thenNestedWithUsage(
                        new MultiLiteralArgument("setDisplayItem", "hand", "all"),
                        new PlayerArgument("player")
                                .withPermission("mlp.admin.command.repair")
                                .executes((sender, args) -> {
                                    final String type = args.getOrDefaultUnchecked(0, "hand");
                                    final var target = args.getByClass(1, org.bukkit.entity.Player.class);
                                    switch (type) {
                                        case "hand" -> {
                                            final ItemStack itemStack = !target.getInventory().getItemInMainHand().isEmpty()
                                                    ? target.getInventory().getItemInMainHand()
                                                    : target.getInventory().getItemInOffHand();

                                            if (itemStack.isEmpty()) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLAYER_REPAIR_HAND_TARGET_NO_ITEM.get(),
                                                        Placeholder.parsed("player", target.getName())
                                                ));
                                                if (sender instanceof Player player)
                                                    sounds.get("player-repair-hand-target-no-setDisplayItem").play(player);
                                                return;
                                            }

                                            this.repairItem(itemStack);
                                        }
                                        case "all" -> Arrays.stream(target.getInventory().getContents())
                                                .forEach(this::repairItem);
                                    }

                                    target.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_REPAIR_RECIPIENT.get(),
                                            Placeholder.parsed("player", sender.getName())
                                    ));
                                    sounds.get("player-repair-recipient").play(target);

                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_REPAIR_SENDER.get(),
                                            Placeholder.parsed("player", target.getName())
                                    ));
                                    if (sender instanceof Player player)
                                        sounds.get("player-repair-sender").play(player);
                                })
                );
    }

    private void repairItem(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta() instanceof Damageable damageable) {
            damageable.setDamage(0);
            itemStack.setItemMeta(damageable);
        }
    }
}
