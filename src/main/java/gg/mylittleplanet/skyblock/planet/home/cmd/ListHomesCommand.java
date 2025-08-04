package gg.mylittleplanet.skyblock.planet.home.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;

import java.util.UUID;

@MLPCommand
public class ListHomesCommand extends CommandAPICommand {

    public ListHomesCommand() {
        super("listhomes");

        this.executesPlayer((sender, args) -> {
                    final UUID playerId = sender.getUniqueId();

                });
    }
}
