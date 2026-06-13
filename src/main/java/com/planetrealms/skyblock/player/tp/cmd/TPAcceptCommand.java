package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.tp.PlayerTPRequestManager;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.skyblock.player.tp.cmd.arg.TPRequestArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class TPAcceptCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerTPRequestManager tpRequestManager = INSTANCE.getPlayerTPRequestManager();

    public TPAcceptCommand() {
        super("tpaccept");

        this.then(new TPRequestArgument()
                .executesPlayer((sender, args) -> {
                    final PRPlayer PRPlayer = this.playerManager.getFromCache(sender.getUniqueId());
                    final TPRequest tpRequest = args.getUnchecked(0);

                    tpRequestManager.acceptTPRequest(PRPlayer, tpRequest);
                })
        );
    }
}
