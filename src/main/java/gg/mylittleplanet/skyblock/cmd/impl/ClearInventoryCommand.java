package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import org.bukkit.entity.Player;

@MLPCommand
public class ClearInventoryCommand extends CommandAPICommand {

    public ClearInventoryCommand() {
        super("clearinventory");

        this.withPermission("mlp.admin.command.clearinventory")
                .withAliases("ci")
                .withArguments(
                        new PlayerArgument("player")
                                .setOptional(true)
                )
                .executesPlayer((sender, args) -> {
                    final var target = args.getByClassOrDefault(0, Player.class, sender);
                    target.getInventory().clear();

                    if (target.equals(sender)) {
                        sender.sendMessage("Your inventory has been cleared.");
                    } else {
                        sender.sendMessage("You have cleared " + target.getName() + "'s inventory.");
                        target.sendMessage("Your inventory has been cleared by " + sender.getName() + ".");
                    }
                });
    }
}
