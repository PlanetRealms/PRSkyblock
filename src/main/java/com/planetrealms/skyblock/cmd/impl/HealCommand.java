package com.planetrealms.skyblock.cmd.impl;

import com.planetrealms.commandapi.arguments.EntitySelectorArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.utils.PermissionUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class HealCommand extends PaperUsageCommandTree {
    private final PRSounds sounds = PRSkyblock.INSTANCE.getSounds();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public HealCommand() {
        super("heal");

        this.withPermission("pr.command.heal")
                .executesPlayer((sender, args) -> {
                    if (this.cooldownManager.handleActionCooldown(sender, "cmd.heal"))
                        return;

                    final int cooldownMillis = PermissionUtils.getMinAmount(sender, "pr.command.heal.cooldown", 0);
                    this.cooldownManager.addActionCooldown(sender, "cmd.heal", cooldownMillis);

                    sender.setHealth(sender.getAttribute(Attribute.MAX_HEALTH).getValue());

                    sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_HEAL.get()));
                    sounds.get("player-heal").play(sender);
                })
                .then(new EntitySelectorArgument.OnePlayer("player")
                        .withPermission("pr.admin.command.feed")
                        .executes((sender, args) -> {
                            final CommandSender cmdTarget = args.getOrDefaultUnchecked(0, sender);
                            if (!(cmdTarget instanceof Player target)) {
                                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_COMMAND_ONLY.get()));
                                return;
                            }
                            target.setHealth(target.getAttribute(Attribute.MAX_HEALTH).getValue());

                            target.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_HEAL_RECIPIENT.get(),
                                    Placeholder.parsed("player", sender.getName())
                            ));
                            sounds.get("player-heal-recipient").play(target);

                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLAYER_HEAL_SENDER.get(),
                                    Placeholder.parsed("player", target.getName())
                            ));
                            if (sender instanceof Player player)
                                sounds.get("player-heal-sender").play(player);
                        })
                );
    }
}
