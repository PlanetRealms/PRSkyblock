package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.MultiLiteralArgument;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Arrays;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class RepairCommand extends UsageCommandTree {
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public RepairCommand() {
        super("repair");

        this.withPermission("mlp.command.repair")
                .withAliases("fix")
                .executesPlayer((sender, args) -> {
                    final String type = args.getOrDefaultUnchecked(0, "hand");
                    switch (type) {
                        case "hand" -> {
                            if (!this.handleHandItemRepair(sender)) return;
                        }
                        case "all" -> {
                            if (!this.cooldownManager.handleActionCooldown(sender, "cmd.repair")) return;

                            final int cooldownMillis = PermissionUtils.getAmount(sender, "mlp.command.repair.cooldown", 0);
                            this.cooldownManager.addActionCooldown(sender, "cmd.repair", cooldownMillis);

                            Arrays.stream(sender.getInventory().getContents())
                                .forEach(this::repairItem);
                        }
                    }

                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR.get()));
                    sounds.get("player-repair").play(sender);
                })
                .then(new MultiLiteralArgument("item", "hand", "all")
                        .executesPlayer((sender, args) -> {
                            final String type = args.getOrDefaultUnchecked(0, "hand");
                            switch (type) {
                                case "hand" -> {
                                    if (!this.handleHandItemRepair(sender)) return;
                                }
                                case "all" -> {
                                    final int cooldownMillis = PermissionUtils.getAmount(sender, "mlp.command.repair.cooldown", 0);
                                    if (!this.cooldownManager.addAndHandleActionCooldown(sender, "cmd.repair", cooldownMillis))
                                        return;
                                    Arrays.stream(sender.getInventory().getContents())
                                        .forEach(this::repairItem);
                                }
                            }

                            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR.get()));
                            sounds.get("player-repair").play(sender);
                        })
                )
                .thenNestedWithUsage(
                        new MultiLiteralArgument("item", "hand", "all"),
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
                                                    sounds.get("player-repair-hand-target-no-item").play(player);
                                                return;
                                            }

                                            if (!(itemStack.getItemMeta() instanceof Damageable)) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLAYER_REPAIR_HAND_TARGET_NO_DURABILITY.get(),
                                                        Placeholder.parsed("player", target.getName())
                                                ));
                                                if (sender instanceof Player player)
                                                    sounds.get("player-repair-hand-target-no-durability").play(player);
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

    private boolean handleHandItemRepair(Player sender) {
        final ItemStack itemStack = !sender.getInventory().getItemInMainHand().isEmpty()
                ? sender.getInventory().getItemInMainHand()
                : sender.getInventory().getItemInOffHand();

        if (itemStack.isEmpty()) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR_HAND_NO_ITEM.get()));
            sounds.get("player-repair-hand-no-item").play(sender);
            return false;
        }

        if (!(itemStack.getItemMeta() instanceof Damageable damageable)) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_REPAIR_HAND_NO_DURABILITY.get()));
            sounds.get("player-repair-hand-no-durability").play(sender);
            return false;
        }

        if (this.cooldownManager.handleActionCooldown(sender, "cmd.repair"))
            return false;

        final int cooldownMillis = PermissionUtils.getAmount(sender, "mlp.command.repair.cooldown", 0);
        this.cooldownManager.addActionCooldown(sender, "cmd.repair", cooldownMillis);

        this.repairItem(itemStack);
        return true;
    }

    private void repairItem(ItemStack itemStack) {
        if (itemStack != null && itemStack.hasItemMeta() && itemStack.getItemMeta() instanceof Damageable damageable) {
            damageable.setDamage(0);
            itemStack.setItemMeta(damageable);
        }
    }
}
