package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
import gg.mylittleplanet.skyblock.player.tp.cmd.arg.TPRequestArgument;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME finish
@MLPCommand
public class TPAcceptCommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = INSTANCE.getPlayerTeleportManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public TPAcceptCommand() {
        super("tpaccept");

        this.then(new TPRequestArgument()
                .executesPlayer((sender, args) -> {
                    final UUID requestSenderId = args.getUnchecked(0);

                    if (!teleportManager.acceptTPRequest(sender, requestSenderId)) {
                        final String requestSenderName = playerManager.getPlayerNameById(requestSenderId);
                        ErrorLog.unexpectedError(sender, "Could not send TPA request from " + requestSenderName + " to " + sender.getName());
                        return;
                    }
                })
        );
    }
}
