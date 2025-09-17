package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;

@MLPCommand
public class FlyCommand extends CommandAPICommand {

    public FlyCommand() {
        super("fly");

        this.withPermission("mlp.command.fly")
                .executesPlayer((sender, args) -> {
                    if (sender.getAllowFlight()) {
                        sender.setAllowFlight(false);
                        sender.setFlying(false);
                        // FIXME add sound and make configurable
                        sender.sendMessage("Set flight mode to false.");
                    } else {
                        sender.setAllowFlight(true);
                        sender.setFlying(true);
                        // FIXME add sound and make configurable
                        sender.sendMessage("Set flight mode to true.");
                    }
                });
    }
}
