package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commandapi.arguments.MultiLiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.Arrays;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class RepairCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public RepairCommand() {
        super("repair");

        this.withPermission("pr.command.repair")
                .withAliases("fix")
                .then(new MultiLiteralArgument("item", "hand", "all")
                        .setOptional(true)
                        .executesPlayer((sender, args) -> {
                            final String type = args.getOrDefaultUnchecked(0, "hand");
                            switch (type) {
                                case "hand" -> {
                                    if (!this.handleHandItemRepair(sender))
                                        return;
                                }
                                case "all" -> {
                                    if (this.cooldownManager.handleActionCooldown(sender, "cmd.repair")) return;

                                    final int cooldownMillis = PermissionUtils.getMinAmount(sender, "pr.command.repair.cooldown", 0);
                                    this.cooldownManager.addActionCooldown(sender, "cmd.repair", cooldownMillis);
                                    Arrays.stream(sender.getInventory().getContents())
                                        .forEach(this::repairItem);
                                }
                            }

                            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_REPAIR.get()));
                            sounds.get("player-repair").play(sender);
                        })
                )
                .thenNestedWithUsage(
                        new MultiLiteralArgument("item", "hand", "all"),
                        new EntitySelectorArgument.OnePlayer("player")
                                .withPermission("pr.admin.command.repair")
                                .executes((sender, args) -> {
                                    final String type = args.getUnchecked(0);
                                    final var target = args.getByClass(1, org.bukkit.entity.Player.class);
                                    switch (type) {
                                        case "hand" -> {
                                            final ItemStack itemStack = !target.getInventory().getItemInMainHand().isEmpty()
                                                    ? target.getInventory().getItemInMainHand()
                                                    : target.getInventory().getItemInOffHand();

                                            if (itemStack.isEmpty()) {
                                                sender.sendMessage(ColorUtils.color(
                                                        PRMessages.PLAYER_REPAIR_HAND_TARGET_NO_ITEM.get(),
                                                        Placeholder.parsed("player", target.getName())
                                                ));
                                                if (sender instanceof Player player)
                                                    sounds.get("player-repair-hand-target-no-item").play(player);
                                                return;
                                            }

                                            if (itemStack.getType().getMaxDurability() <= 0) {
                                                sender.sendMessage(ColorUtils.color(
                                                        PRMessages.PLAYER_REPAIR_HAND_TARGET_NO_DURABILITY.get(),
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
                                            PRMessages.PLAYER_REPAIR_RECIPIENT.get(),
                                            Placeholder.parsed("player", sender.getName())
                                    ));
                                    sounds.get("player-repair-recipient").play(target);

                                    sender.sendMessage(ColorUtils.color(
                                            PRMessages.PLAYER_REPAIR_SENDER.get(),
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
            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_REPAIR_HAND_NO_ITEM.get()));
            sounds.get("player-repair-hand-no-item").play(sender);
            return false;
        }

        if (itemStack.getType().getMaxDurability() <= 0) {
            sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_REPAIR_HAND_NO_DURABILITY.get()));
            sounds.get("player-repair-hand-no-durability").play(sender);
            return false;
        }

        if (this.cooldownManager.handleActionCooldown(sender, "cmd.repair"))
            return false;

        final int cooldownMillis = PermissionUtils.getMinAmount(sender, "pr.command.repair.cooldown", 0);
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
