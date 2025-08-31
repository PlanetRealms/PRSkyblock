package gg.mylittleplanet.skyblock.season.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.season.GlobalSeasonManager;
import org.bukkit.command.CommandSender;

@MLPCommand
public class AdminSeasonCommand extends CommandAPICommand {

    private final GlobalSeasonManager seasonManager = MLPSkyblock.INSTANCE.getGlobalSeasonManager();

    public AdminSeasonCommand() {
        super("adminseason");
        this.withPermission("mlp.admin.command.adminseason")
                .withSubcommand(new CommandAPICommand("end")
                        .executes(this::onEnd)
                );
    }

    private void onEnd(CommandSender sender, CommandArguments args) {
        this.seasonManager.endCurrentSeason();
    }
}
