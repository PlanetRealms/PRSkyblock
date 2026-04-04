package gg.mylittleplanet.skyblock.planet.cmd.admin;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.StringArgument;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.cmd.admin.sub.*;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.arg.PastesDevLinkArgument;
import gg.mylittleplanet.toolkit.command.arg.PatternArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;

@MLPCommand
public class AdminPlanetCommand extends PaperUsageCommandTree {

    public AdminPlanetCommand() {
        super("adminplanet");

        this.thenNestedWithUsage(
                        new LiteralArgument("tag"),
                        new LiteralArgument("set"),
                        new KnownPlayerNameArgument("player", true),
                        new StringArgument("tag")
                                .executesPlayer(new AdminPlanetTagSetCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("tag"),
                        new LiteralArgument("remove"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer(new AdminPlanetTagRemoveCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("tag"),
                        new LiteralArgument("removelink"),
                        new PastesDevLinkArgument("pastes.dev link")
                                .executesPlayer(new AdminPlanetTagRemoveLinkCmdExecutor())
                )
                .thenNestedWithUsage(
                        new LiteralArgument("tag"),
                        new LiteralArgument("search"),
                        new PatternArgument("pattern")
                                .executesPlayer(new AdminPlanetTagSearchCmdExecutor())
                );
    }
}