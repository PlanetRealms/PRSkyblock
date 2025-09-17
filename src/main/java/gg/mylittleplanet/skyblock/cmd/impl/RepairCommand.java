package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.MultiLiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Arrays;

@MLPCommand
public class RepairCommand extends CommandAPICommand {

    public RepairCommand() {
        super("repair");

        this.withPermission("mlp.command.repair")
                .withAliases("fix")
                .withArguments(
                        new MultiLiteralArgument("item", "hand", "all")
                                .setOptional(true),
                        new PlayerArgument("player")
                                .withPermission("mlp.admin.command.repair")
                                .executesPlayer((sender, args) -> {
                                    final String type = args.getOrDefaultUnchecked(0, "hand");
                                    final var target = args.getByClass(1, org.bukkit.entity.Player.class);
                                    switch (type) {
                                        case "hand" -> {
                                            final ItemStack itemStack = !target.getInventory().getItemInMainHand().isEmpty()
                                                    ? target.getInventory().getItemInMainHand()
                                                    : target.getInventory().getItemInOffHand();

                                            if (itemStack.isEmpty()) {
                                                // FIXME play sound and make configurable
                                                sender.sendMessage("§cThe target player must be holding an item to repair it.");
                                                return;
                                            }

                                            this.repairItem(itemStack);
                                        }
                                        case "all" -> Arrays.stream(target.getInventory().getContents())
                                                .forEach(this::repairItem);
                                    }

                                    // FIXME play sound and make configurable
                                    target.sendMessage("§aYour item(s) have been repaired by " + sender.getName() + ".");
                                    sender.sendMessage("§aYou have repaired " + target.getName() + "'s item(s).");
                                })
                )
                .executesPlayer((sender, args) -> {
                    final String type = args.getOrDefaultUnchecked(0, "hand");
                    switch (type) {
                        case "hand" -> {
                            final ItemStack itemStack = !sender.getInventory().getItemInMainHand().isEmpty()
                                    ? sender.getInventory().getItemInMainHand()
                                    : sender.getInventory().getItemInOffHand();

                            if (itemStack.isEmpty()) {
                                // FIXME play sound and make configurable
                                sender.sendMessage("§cYou must be holding an item to repair it.");
                                return;
                            }

                            this.repairItem(itemStack);
                        }
                        case "all" -> Arrays.stream(sender.getInventory().getContents())
                                .forEach(this::repairItem);
                    }

                    // FIXME play sound and make configurable
                    sender.sendMessage("§aYour item(s) have been repaired.");
                });
    }

    private void repairItem(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta() instanceof Damageable damageable) {
            damageable.setDamage(0);
            itemStack.setItemMeta(damageable);
        }
    }
}
