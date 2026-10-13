package com.planetrealms.skyblock.planet.cmd.admin;

import com.planetrealms.commandapi.arguments.BooleanArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.cmd.admin.sub.*;
import com.planetrealms.skyblock.planet.cmd.arg.LockablePlanetRegionArgument;
import com.planetrealms.skyblock.planet.cmd.arg.UnlockablePlanetRegionArgument;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.arg.PastesDevLinkArgument;
import com.planetrealms.toolkit.command.arg.PatternArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

/**
 * Administrative planet operations; region editing lives in PRRegionTool.
 */
@PRCommand
public final class AdminPlanetCommand extends PaperUsageCommandTree {
    public AdminPlanetCommand() {
        super("adminplanet");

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
                        new LiteralArgument("region"),
                        new LiteralArgument("unlock"),
                        new UnlockablePlanetRegionArgument()
                                .executesPlayer((player, args) -> {
                                    this.unlockRegion(player, args.getUnchecked(0), false);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("region"),
                        new LiteralArgument("unlock"),
                        new UnlockablePlanetRegionArgument(),
                        new BooleanArgument("bypassRequirements")
                                .executesPlayer((player, args) -> {
                                    this.unlockRegion(player, args.getUnchecked(0), args.getUnchecked(1));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("region"),
                        new LiteralArgument("lock"),
                        new LockablePlanetRegionArgument()
                                .executesPlayer((player, args) -> {
                                    this.lockRegion(player, args.getUnchecked(0));
                                })
                );
    }

    private void unlockRegion(
            @NotNull Player player,
            @NotNull String regionId,
            boolean bypassRequirements
    ) {
        final var instance = PRSkyblock.INSTANCE.getPlanetManager()
                .getInstanceFromWorld(player.getWorld().getName());
        if (instance == null) {
            player.sendMessage(ColorUtils.color("<red>Enter a loaded planet world first."));
            return;
        }

        final boolean unlocked = instance.unlockRegion(regionId, bypassRequirements);
        player.sendMessage(ColorUtils.color(unlocked
                ? "<green>Unlocked region: <white>" + regionId
                : "<red>Region is locked, already unlocked, or requirements are not met: <white>" + regionId
        ));
    }

    private void lockRegion(@NotNull Player player, @NotNull String regionId) {
        final var instance = PRSkyblock.INSTANCE.getPlanetManager()
                .getInstanceFromWorld(player.getWorld().getName());
        if (instance == null) {
            player.sendMessage(ColorUtils.color("<red>Enter a loaded planet world first."));
            return;
        }

        final boolean locked = instance.lockRegion(regionId);
        player.sendMessage(ColorUtils.color(locked
                ? "<green>Locked region: <white>" + regionId
                : "<red>Region cannot be locked without breaking progression: <white>" + regionId
        ));
    }
}
