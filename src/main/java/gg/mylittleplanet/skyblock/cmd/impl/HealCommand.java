package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class HealCommand extends UsageCommandTree {
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public HealCommand() {
        super("heal");

        this.withPermission("mlp.command.heal")
                .executesPlayer((sender, args) -> {
                    if (!this.cooldownManager.handleActionCooldown(sender, "cmd.heal"))
                        return;

                    final int cooldownMillis = PermissionUtils.getAmount(sender, "mlp.command.heal.cooldown", 0);
                    this.cooldownManager.addActionCooldown(sender, "cmd.heal", cooldownMillis);

                    sender.setHealth(sender.getAttribute(Attribute.MAX_HEALTH).getValue());

                    sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_HEAL.get()));
                    sounds.get("player-heal").play(sender);
                })
                .then(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.feed")
                        .executes((sender, args) -> {
                            final CommandSender cmdTarget = args.getOrDefaultUnchecked(0, sender);
                            if (!(cmdTarget instanceof Player target)) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_COMMAND_ONLY.get()));
                                return;
                            }
                            target.setHealth(target.getAttribute(Attribute.MAX_HEALTH).getValue());

                            target.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_HEAL_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName())
                            ));
                            sounds.get("player-heal-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLAYER_HEAL_SENDER.get(),
                                    Placeholder.parsed("player", target.getName())
                            ));
                            if (sender instanceof Player player)
                                sounds.get("player-heal-sender").play(player);
                        })
                );
    }
}
