package gg.mylittleplanet.skyblock.season.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.command.CommandSender;

@MLPCommand
public class AdminSeasonCommand extends PaperUsageCommandTree {

    private final GlobalSeasonManager seasonManager = MLPSkyblock.INSTANCE.getGlobalSeasonManager();

    public AdminSeasonCommand() {
        super("adminseason");
        this.withPermission("mlp.admin.command.adminseason")
                .then(new LiteralArgument("end")
                        .executes(this::onEnd)
                );
    }

    private void onEnd(CommandSender sender, CommandArguments args) {
        if (!this.seasonManager.endCurrentSeason())
            sender.sendMessage(ColorUtils.color(
                    "<red>Unable to finish current season. Next seasonal data not found."
            ));
    }
}
