
package com.planetrealms.skyblock.planet.cmd.admin;

import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.commandapi.arguments.BooleanArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.cmd.admin.sub.*;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.arg.PastesDevLinkArgument;
import com.planetrealms.toolkit.command.arg.PatternArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;

@PRCommand
public class AdminPlanetCommand extends PaperUsageCommandTree {
    private final AdminPlanetBorderTool borderTool = new AdminPlanetBorderTool();
    private final AdminPlanetRegionTool regionTool = new AdminPlanetRegionTool();

    public AdminPlanetCommand() {
        super("adminplanet");

        PRSkyblock.INSTANCE.registerListener(this.borderTool);
        PRSkyblock.INSTANCE.registerListener(this.regionTool);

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
                        new LiteralArgument("regiontool"),
                        new LiteralArgument("select"),
                        new StringArgument("regionId")
                                .executesPlayer((player, args) ->
                                        this.regionTool.select(player, args.getUnchecked(0)))
                )
                .thenNestedWithUsage(
                        new LiteralArgument("regiontool"),
                        new LiteralArgument("starting"),
                        new StringArgument("regionId")
                                .executesPlayer((player, args) ->
                                        this.regionTool.starting(player, args.getUnchecked(0)))
                )
                .thenNestedWithUsage(
                        new LiteralArgument("regiontool"),
                        new LiteralArgument("link"),
                        new StringArgument("from"),
                        new StringArgument("to")
                                .executesPlayer((player, args) ->
                                        this.regionTool.link(player, args.getUnchecked(0), args.getUnchecked(1)))
                )
                .thenNestedWithUsage(
                        new LiteralArgument("regiontool"),
                        new LiteralArgument("verify")
                                .executesPlayer((player, _) -> this.regionTool.verify(player))
                )
                .thenNestedWithUsage(
                        new LiteralArgument("regiontool"),
                        new LiteralArgument("export")
                                .executesPlayer((player, _) -> this.regionTool.export(player))
                )
                .thenNestedWithUsage(
                        new LiteralArgument("regiontool"),
                        new LiteralArgument("clear")
                                .executesPlayer((player, _) -> this.regionTool.clear(player))
                )
                .thenNestedWithUsage(
                        new LiteralArgument("region"),
                        new LiteralArgument("unlock"),
                        new StringArgument("regionId"),
                        new BooleanArgument("bypassRequirements")
                                .executesPlayer((player, args) -> {
                                    final var planet = PRSkyblock.INSTANCE.getPlanetManager()
                                            .getInstanceFromWorld(player.getWorld().getName());
                                    if (planet == null) {
                                        player.sendMessage(ColorUtils.color("<red>Enter a loaded planet first."));
                                        return;
                                    }

                                    final String regionId = args.getUnchecked(0);
                                    final boolean bypass = args.getUnchecked(1);
                                    final var regions = planet.getPlanetData().getPlanetConfig().regions();
                                    if (regions == null) {
                                        player.sendMessage(ColorUtils.color("<red>This template has no regions configured."));
                                        return;
                                    }

                                    if (!bypass) {
                                        player.sendMessage(ColorUtils.color(
                                                "<red>Requirement-aware unlocking is not implemented yet."
                                        ));
                                        return;
                                    }

                                    if (!planet.unlockRegion(regionId)) {
                                        player.sendMessage(ColorUtils.color(
                                                "<red>Region is not unlockable from your currently unlocked regions."
                                        ));
                                        return;
                                    }

                                    player.sendMessage(ColorUtils.color(
                                            "<green>Unlocked region: <white>" + regionId
                                    ));
                                })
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
