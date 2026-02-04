package gg.mylittleplanet.skyblock.player.tp.cmd;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class ToggleTPCommand extends PaperUsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    public ToggleTPCommand() {
        super("toggletp");

        this.executesPlayer((sender, args) -> {
            final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

            if (player.isTpaEnabled()) {
                player.setTpaEnabled(false);
                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_DISABLED.get()));
                sounds.get("player-tpa-disabled").play(sender);
            } else {
                player.setTpaEnabled(true);
                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPA_ENABLED.get()));
                sounds.get("player-tpa-enabled").play(sender);
            }
        });
    }
}
