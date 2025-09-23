package gg.mylittleplanet.skyblock.player.teleport.cmd;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;

@MLPCommand
public class ToggleTPCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public ToggleTPCommand() {
        super("toggletp");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

            if (player.isTpaEnabled()) {
                player.setTpaEnabled(false);
                // FIXME send msg and sound
            } else {
                player.setTpaEnabled(true);
                // FIXME send msg and sound
            }
        });
    }
}
