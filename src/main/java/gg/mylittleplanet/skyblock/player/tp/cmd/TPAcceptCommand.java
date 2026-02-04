package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTPRequestManager;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.skyblock.player.tp.cmd.arg.TPRequestArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPAcceptCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    public TPAcceptCommand() {
        super("tpaccept");

        this.then(new TPRequestArgument()
                .executesPlayer((sender, args) -> {
                    final MLPPlayer mlpPlayer = this.playerManager.getFromCache(sender.getUniqueId());
                    final TPRequest tpRequest = args.getUnchecked(0);

                    tpRequestManager.acceptTPRequest(mlpPlayer, tpRequest);
                })
        );
    }
}
