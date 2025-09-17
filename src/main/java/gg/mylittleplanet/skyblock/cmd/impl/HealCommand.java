package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

@MLPCommand
public class HealCommand extends CommandAPICommand {

    public HealCommand() {
        super("heal");

        this.withPermission("mlp.command.heal")
                .executesPlayer((sender, args) -> {
                    sender.setHealth(sender.getAttribute(Attribute.MAX_HEALTH).getValue());
                    sender.sendMessage("You have been healed.");
                })
                .withArguments(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.feed")
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);
                            target.setHealth(target.getAttribute(Attribute.MAX_HEALTH).getValue());
                            sender.sendMessage("You have healed " + target.getName() + ".");
                            target.sendMessage("You have been healed by " + sender.getName() + ".");
                        })
                );
    }
}
