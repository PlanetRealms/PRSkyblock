package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.PlayerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import org.bukkit.entity.Player;

@MLPCommand
public class FeedCommand extends CommandAPICommand {

    public FeedCommand() {
        super("feed");

        this.withPermission("mlp.command.feed")
                .withAliases("eat")
                .executesPlayer((sender, args) -> {
                    sender.setFoodLevel(20);
                    sender.setSaturation(20f);
                    // FIXME add sound and make configurable
                    sender.sendMessage("You have been fed.");
                })
                .withArguments(new PlayerArgument("player")
                        .withPermission("mlp.admin.command.feed")
                        .executesPlayer((sender, args) -> {
                            final var target = args.getByClass(0, Player.class);
                            target.setFoodLevel(20);
                            target.setSaturation(20f);
                            // FIXME add sound and make configurable
                            target.sendMessage("You have been fed by " + sender.getName() + ".");
                            sender.sendMessage("You have fed " + target.getName() + ".");
                        })
                );
    }
}
