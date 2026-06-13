package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import com.planetrealms.skyblock.player.tp.TPRequest;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

@PRCommand
public class TPAHereCommand extends PaperUsageCommandTree {

    public TPAHereCommand() {
        super("tpahere");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    TPACommand.handleTPRequest(sender, args, TPRequest.Type.TP_HERE);
                })
        );
    }
}
