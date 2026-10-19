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
import org.bukkit.Bukkit;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;
import java.util.Set;
import java.util.Map;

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
                                    this.unlockRegion(player, args.getUnchecked(0), true);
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
                )
                .thenNestedWithUsage(
                        new LiteralArgument("region"),
                        new LiteralArgument("info")
                                .executesPlayer((player, args) -> {
                                    this.regionInfo(player, null);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("region"),
                        new LiteralArgument("info"),
                        new KnownPlayerNameArgument("player", false)
                                .executesPlayer((player, args) -> {
                                    this.regionInfo(player, args.getUnchecked(0));
                                })
                );
    }

    private void unlockRegion(
            @NotNull Player player,
            @NotNull String regionId,
            boolean bypassRequirements
    ) {
        final var instance = PRSkyblock.INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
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
        final var instance = PRSkyblock.INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
        if (instance == null) {
            player.sendMessage(ColorUtils.color("<red>Enter a loaded planet world first."));
            return;
        }

        final Set<String> before = instance.getPlanetData().getUnlockedRegions();
        final boolean locked = instance.lockRegion(regionId);
        if (!locked) {
            player.sendMessage(ColorUtils.color(
                    "<red>Cannot lock region <white>" + regionId
                            + "<red> (unknown, not unlocked, or the starting region)."));
            return;
        }
        final var revoked = new java.util.TreeSet<>(before);
        revoked.removeAll(instance.getPlanetData().getUnlockedRegions());
        player.sendMessage(ColorUtils.color("<green>Revoked regions: <white>"
                + String.join(", ", revoked)
                + "<gray>. These can be unlocked again normally."));
    }

    private void regionInfo(@NotNull Player sender, String playerName) {
        if (playerName == null) {
            final var instance = PRSkyblock.INSTANCE.getPlanetManager()
                    .getInstanceFromWorld(sender.getWorld().getName());
            if (instance == null) {
                sender.sendMessage(ColorUtils.color(
                        "<red>Enter a loaded planet or specify /adminplanet region info <player>."));
                return;
            }
            this.sendRegionInfo(sender, RemotePlanetData.of(instance.getPlanetData()));
            return;
        }

        // A named player's planet may only exist in the database.
        // Resolve that data asynchronously, then send chat on the main thread.
        Bukkit.getScheduler().runTaskAsynchronously(PRSkyblock.INSTANCE, () -> {
            final var playerManager = PRSkyblock.INSTANCE.getPlayerManager();
            final UUID playerId = playerManager.getPlayerIdByName(playerName);
            final UUID planetId = playerId == null
                    ? null : playerManager.getPlanetIdForPlayer(playerId);
            final RemotePlanetData data = planetId == null ? null
                    : PRSkyblock.INSTANCE.getRemotePlanetManager()
                    .getPlanetDataByPlanetId(planetId, true);
            Bukkit.getScheduler().runTask(PRSkyblock.INSTANCE, () -> {
                if (!sender.isOnline()) return;
                if (data == null) {
                    sender.sendMessage(ColorUtils.color(
                            "<red>Could not find a planet for <white>" + playerName));
                } else {
                    this.sendRegionInfo(sender, data);
                }
            });
        });
    }

    private void sendRegionInfo(@NotNull Player sender, @NotNull RemotePlanetData planet) {
        final var config = planet.getPlanetConfig().regions();
        final Set<String> unlocked = planet.getUnlockedRegions();
        sender.sendMessage(ColorUtils.color(
                "<gold><bold>Planet regions <gray>(<green>" + unlocked.size()
                        + " unlocked<gray> / <red>"
                        + (config.regions().size() - unlocked.size()) + " locked<gray>)"));
        sender.sendMessage(ColorUtils.color(
                "<gray>Planet: <white>" + planet.getPlanetId()
                        + "<gray> | Starting region: <white>" + config.startingRegion()));

        config.regions().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    final String id = entry.getKey();
                    final var region = entry.getValue();
                    final String status = unlocked.contains(id)
                            ? "<green>UNLOCKED"
                            : config.canUnlock(unlocked, id) ? "<yellow>AVAILABLE" : "<red>LOCKED";
                    final String name = region.levelUpgrade() == null
                            ? id : region.levelUpgrade().name();
                    sender.sendMessage(ColorUtils.color(
                            status + " <gray>[<white>" + id + "<gray>] <region>"
                                    + " <dark_gray>(unlocks: <gray>"
                                    + (region.unlocks().isEmpty()
                                    ? "-" : String.join(", ", region.unlocks()))
                                    + "<dark_gray>)",
                            Placeholder.component("region", ColorUtils.color(name))));
                });
    }

}
