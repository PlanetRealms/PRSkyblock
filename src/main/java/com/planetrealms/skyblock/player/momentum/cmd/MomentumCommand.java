package com.planetrealms.skyblock.player.momentum.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.momentum.MomentumData;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class MomentumCommand extends PaperUsageCommandTree {

    public MomentumCommand() {
        super("momentum");

        this.then(new LiteralArgument("end")
                .executesPlayer((sender, args) -> {
                    final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(sender.getUniqueId());
                    final MomentumData momentumData = prPlayer.getMomentumData();
                    if (!momentumData.hasBooster()) {
                        sender.sendMessage(ColorUtils.color(PRMessages.NO_MOMENTUM_STREAK.get()));
                        return;
                    }

                    momentumData.resetMomentumData();
                    sender.sendMessage(ColorUtils.color(PRMessages.MOMENTUM_STREAK_ENDED_MANUALLY.get()));
                })
        );
    }
}
