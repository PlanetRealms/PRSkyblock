
package com.planetrealms.skyblock.planet.cmd.admin;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.cmd.admin.sub.*;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.arg.PastesDevLinkArgument;
import com.planetrealms.toolkit.command.arg.PatternArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

@PRCommand
public class AdminPlanetCommand extends PaperUsageCommandTree {
    private final AdminPlanetBorderTool borderTool = new AdminPlanetBorderTool();

    public AdminPlanetCommand() {
        super("adminplanet");

        PRSkyblock.INSTANCE.registerListener(this.borderTool);

        this.withPermission("pr.admin.command.adminplanet")
                .thenNestedWithUsage(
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
                )

                .thenNestedWithUsage(
                        new LiteralArgument("bordertool")
                                .executesPlayer((player, _) -> {
                                    this.borderTool.toggle(player);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bordertool"),
                        new LiteralArgument("clear")
                                .executesPlayer((player, _) -> {
                                    this.borderTool.clear(player);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bordertool"),
                        new LiteralArgument("clearall")
                                .executesPlayer((player, _) -> {
                                    this.borderTool.clearAll(player);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bordertool"),
                        new LiteralArgument("verify")
                                .executesPlayer((player, _) -> {
                                    this.borderTool.verify(player);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bordertool"),
                        new LiteralArgument("export")
                                .executesPlayer((player, _) -> {
                                    this.borderTool.export(player);
                                })
                );
    }
}
