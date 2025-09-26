package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.tp.TPRequest;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

@MLPCommand
public class TPAHereCommand extends UsageCommandTree {

    public TPAHereCommand() {
        super("tpahere");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    TPACommand.handleTPRequest(sender, args, TPRequest.Type.TP_HERE);
                })
        );
    }
}
