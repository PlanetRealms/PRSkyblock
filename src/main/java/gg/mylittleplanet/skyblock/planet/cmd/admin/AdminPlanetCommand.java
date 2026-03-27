package gg.mylittleplanet.skyblock.planet.cmd.admin;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.cmd.admin.sub.AdminPlanetTagBlockCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.admin.sub.AdminPlanetTagRemoveCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.admin.sub.AdminPlanetTagSetCmdExecutor;
import gg.mylittleplanet.skyblock.planet.cmd.admin.sub.AdminPlanetTagUnblockCmdExecutor;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

@MLPCommand
public class AdminPlanetCommand extends PaperUsageCommandTree {

    public AdminPlanetCommand() {
        super("adminplanet");

        // /adminplanet tag set <player> <tag>
        this.thenNestedWithUsage(
                new LiteralArgument("tag"),
                new LiteralArgument("set"),
                new KnownPlayerNameArgument("player", true),
                new StringArgument("tag")
                        .executesPlayer(new AdminPlanetTagSetCmdExecutor())
        )
        // /adminplanet tag remove <player>
        .thenNestedWithUsage(
                new LiteralArgument("tag"),
                new LiteralArgument("remove"),
                new KnownPlayerNameArgument("player", true)
                        .executesPlayer(new AdminPlanetTagRemoveCmdExecutor())
        )
        // /adminplanet tag block <tag>
        .thenNestedWithUsage(
                new LiteralArgument("tag"),
                new LiteralArgument("block"),
                new StringArgument("tag")
                        .executesPlayer(new AdminPlanetTagBlockCmdExecutor())
        )
        // /adminplanet tag unblock <tag>
        .thenNestedWithUsage(
                new LiteralArgument("tag"),
                new LiteralArgument("unblock"),
                new StringArgument("tag")
                        .executesPlayer(new AdminPlanetTagUnblockCmdExecutor())
        );
    }
}