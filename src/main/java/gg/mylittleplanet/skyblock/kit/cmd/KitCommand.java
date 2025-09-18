package gg.mylittleplanet.skyblock.kit.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.kit.cmd.arg.KitArgument;
import gg.mylittleplanet.skyblock.kit.config.KitConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;

@MLPCommand
public class KitCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    public KitCommand() {
        super("kit");

        // FIXME finish no args case
        this.withArguments(new KitArgument())
                .executesPlayer((sender, args) -> {
                   final KitConfig kitConfig = args.getUnchecked(0);
                   final MLPPlayer player = playerManager.getFromCache(sender.getUniqueId());

                   // FIXME give kit to player
                });
    }
}
