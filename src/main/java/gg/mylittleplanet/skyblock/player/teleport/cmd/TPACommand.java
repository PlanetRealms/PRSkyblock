package gg.mylittleplanet.skyblock.player.teleport.cmd;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.teleport.PlayerTeleportManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

import java.util.UUID;

@MLPCommand
public class TPACommand extends UsageCommandTree {
    private final PlayerTeleportManager teleportManager = MLPSkyblock.INSTANCE.getPlayerTeleportManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public TPACommand() {
        super("tpa");

        this.then(new OnlinePlayerNameArgument("player", true)
                .executesPlayer((sender, args) -> {
                    final UUID senderId = sender.getUniqueId();
                    final String targetName = args.getUnchecked(0);
                    final UUID targetId = playerManager.getPlayerIdByName(targetName);
                    if (teleportManager.hasTPRequest(targetId, senderId)) {
                        // FIXME send sound and msg from config
                        sender.sendMessage("§cYou have already sent a teleport request to " + targetName + "!");
                        return;
                    }

                    final RemotePlayerData target = playerManager.getRemotePlayerData(targetId);
                    if (!target.isTpaEnabled()) {
                        // FIXME send sound and msg from config
                        sender.sendMessage("§c" + targetName + " has disabled teleport requests!");
                        return;
                    }

                    if (!teleportManager.sendTPRequest(sender, targetId)) {
                        // FIXME send sound and msg from config
                        sender.sendMessage("§cCould not send teleport request to " + targetName + "!");
                        return;
                    }
                })
        );
    }
}
