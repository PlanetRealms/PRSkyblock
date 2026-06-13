package com.planetrealms.skyblock.player.tp.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class ToggleTPCommand extends PaperUsageCommandTree {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public ToggleTPCommand() {
        super("toggletp");

        this.executesPlayer((sender, args) -> {
            final PRPlayer player = playerManager.getFromCache(sender.getUniqueId());

            if (player.isTpaEnabled()) {
                player.setTpaEnabled(false);
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPA_DISABLED.get()));
                sounds.get("player-tpa-disabled").play(sender);
            } else {
                player.setTpaEnabled(true);
                sender.sendMessage(ColorUtils.color(PRMessages.PLAYER_TPA_ENABLED.get()));
                sounds.get("player-tpa-enabled").play(sender);
            }
        });
    }
}
