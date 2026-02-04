package gg.mylittleplanet.skyblock.player.momentum.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class MomentumCommand extends PaperUsageCommandTree {

    public MomentumCommand() {
        super("momentum");

        this.then(new LiteralArgument("end")
                .executesPlayer((sender, args) -> {
                    final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
                    final MomentumData momentumData = mlpPlayer.getMomentumData();
                    if (!momentumData.hasBooster()) {
                        sender.sendMessage(ColorUtils.color(MLPMessages.NO_MOMENTUM_STREAK.get()));
                        return;
                    }

                    momentumData.resetMomentumData();
                    sender.sendMessage(ColorUtils.color(MLPMessages.MOMENTUM_STREAK_ENDED_MANUALLY.get()));
                })
        );
    }
}
