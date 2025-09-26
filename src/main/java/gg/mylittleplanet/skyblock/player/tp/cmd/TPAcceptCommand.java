package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.player.tp.cmd.arg.TPRequestArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPAcceptCommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();

    public TPAcceptCommand() {
        super("tpaccept");

        this.then(new TPRequestArgument()
                .executesPlayer((sender, args) -> {
                    final TPRequest tpRequest = args.getUnchecked(0);

                    teleportManager.acceptTPRequest(sender, tpRequest);
                })
        );
    }
}
