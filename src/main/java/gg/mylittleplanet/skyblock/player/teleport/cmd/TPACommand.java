package gg.mylittleplanet.skyblock.player.teleport.cmd;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.teleport.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

@MLPCommand
public class TPACommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = MLPSkyblock.INSTANCE.getPlayerTeleportManager();

    public TPACommand() {
        super("tpa");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    final String targetName = args.getUnchecked(0);
                    // TODO send tp request
                })
        );
    }
}
