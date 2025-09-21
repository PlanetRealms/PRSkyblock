package gg.mylittleplanet.skyblock.chat.cmd;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import org.bukkit.entity.Player;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class SocialSpyCommand extends UsageCommandTree {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public SocialSpyCommand() {
        super("socialspy");
        this.withPermission("mlp.admin.command.socialspy")
                .executesPlayer(this::onSocialSpy);
    }

    private void onSocialSpy(Player player, CommandArguments args) {
        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        mlpPlayer.setSpying(!mlpPlayer.isSpying());

        player.sendMessage(ColorUtils.color(
                mlpPlayer.isSpying() ?
                        MLPMessages.SOCIAL_SPY_ENABLED.get() :
                        MLPMessages.SOCIAL_SPY_DISABLED.get())
        );
    }
}
