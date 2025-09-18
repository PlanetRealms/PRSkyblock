package gg.mylittleplanet.skyblock.kit.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;

// FIXME finish this
@MLPCommand
public class AdminKitCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public AdminKitCommand() {
        super("kit");

        this.withSubcommand(new CommandAPICommand("contents")

        );
    }
}
