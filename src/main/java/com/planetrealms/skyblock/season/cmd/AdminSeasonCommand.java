package com.planetrealms.skyblock.season.cmd;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.season.GlobalSeasonManager;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.command.CommandSender;

@PRCommand
public class AdminSeasonCommand extends PaperUsageCommandTree {

    private final GlobalSeasonManager seasonManager = PRSkyblock.INSTANCE.getGlobalSeasonManager();

    public AdminSeasonCommand() {
        super("adminseason");
        this.withPermission("pr.admin.command.adminseason")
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
