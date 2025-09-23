package gg.mylittleplanet.skyblock.player.teleport.cmd;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.teleport.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

@MLPCommand
public class TPAHereCommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = MLPSkyblock.INSTANCE.getPlayerTeleportManager();

    public TPAHereCommand() {
        super("tpahere");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    final String targetName = args.getUnchecked(0);
                    // TODO send tphere request
                })
        );
    }
}
