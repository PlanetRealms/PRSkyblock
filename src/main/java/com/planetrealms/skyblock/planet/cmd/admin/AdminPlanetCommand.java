package com.planetrealms.skyblock.planet.cmd.admin;

import com.planetrealms.commandapi.arguments.BooleanArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commandapi.arguments.StringArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.planet.cmd.admin.sub.*;
import com.planetrealms.skyblock.planet.cmd.arg.LockablePlanetRegionArgument;
import com.planetrealms.skyblock.planet.cmd.arg.UnlockablePlanetRegionArgument;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionLockStatus;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.arg.PastesDevLinkArgument;
import com.planetrealms.toolkit.command.arg.PatternArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Collectors;

import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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
                        new BooleanArgument("bypassPoints")
                                .executesPlayer((player, args) -> {
                                    this.unlockRegion(player, args.getUnchecked(0), args.getUnchecked(1));
                                })
                )
                // FIXME make these lock and unlock and info commands work on remote planets too, not just the planet the player is currently in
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
                                .executesPlayer((player, _) -> {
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
            boolean bypassPoints
    ) {
        final var instance = INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
        if (instance == null) {
            player.sendMessage(ColorUtils.color("<red>Enter a loaded planet world first."));
            return;
        }

        final boolean unlocked = instance.unlockRegion(regionId, bypassPoints);
        player.sendMessage(ColorUtils.color(
                unlocked
                        ? "<green>Unlocked region: <white>" + regionId
                        : "<red>Region is unavailable, already unlocked, or no unlock points remain: <white>" + regionId
        ));
    }

    private void lockRegion(@NotNull Player player, @NotNull String regionId) {
        final var instance = INSTANCE.getPlanetManager().getInstanceFromWorld(player.getWorld().getName());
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
        final var revoked = new TreeSet<>(before);
        revoked.removeAll(instance.getPlanetData().getUnlockedRegions());
        player.sendMessage(ColorUtils.color("<green>Revoked regions: <white>"
                + String.join(", ", revoked)
                + "<gray>. These can be unlocked again normally."));
    }

    private void regionInfo(@NotNull Player sender, String playerName) {
        if (playerName == null) {
            final var instance = INSTANCE.getPlanetManager()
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
        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> {
            final var playerManager = INSTANCE.getPlayerManager();
            final UUID playerId = playerManager.getPlayerIdByName(playerName);
            final UUID planetId = playerId == null
                    ? null : playerManager.getPlanetIdForPlayer(playerId);
            final RemotePlanetData data = planetId == null ? null
                    : INSTANCE.getRemotePlanetManager()
                    .getPlanetDataByPlanetId(planetId, true);

            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                if (!sender.isOnline()) return;
                if (data == null) {
                    sender.sendMessage(ColorUtils.color("<red>Could not find a planet for <white><player>",
                            Placeholder.unparsed("player", playerName)));
                } else {
                    this.sendRegionInfo(sender, data);
                }
            }));
        }));
    }

    private void sendRegionInfo(@NotNull Player sender, @NotNull RemotePlanetData planet) {
        final var config = planet.getPlanetConfig().regionsConfig();
        final Set<String> unlocked = planet.getUnlockedRegions();

        // Group by current state, then sort consistently within each group.
        final var groups = new EnumMap<PlanetRegionLockStatus, List<PlanetRegionConfig>>(
                PlanetRegionLockStatus.class);
        for (final var status : PlanetRegionLockStatus.values())
            groups.put(status, new ArrayList<>());

        config.getRegions().values().stream()
                .sorted(Comparator.comparing(PlanetRegionConfig::id))
                .forEach(
                        region -> {
                            final PlanetRegionLockStatus status = unlocked.contains(region.id())
                                    ? PlanetRegionLockStatus.UNLOCKED
                                    : config.canUnlock(unlocked, region.id())
                                            ? PlanetRegionLockStatus.AVAILABLE
                                            : PlanetRegionLockStatus.LOCKED;
                            groups.get(status).add(region);
                        }
                );

        final int total = config.getRegions().size();
        final int available = groups.get(PlanetRegionLockStatus.AVAILABLE).size();
        final int locked = groups.get(PlanetRegionLockStatus.LOCKED).size();

        final var message = Component.text()
                .append(ColorUtils.color("<dark_gray>━━━━━━━━ <gold><bold>Planet Regions</bold> <dark_gray>━━━━━━━━"))
                .append(Component.newline())
                .append(ColorUtils.color("<gray>Planet: <white><planet>",
                        Placeholder.unparsed("planet", planet.getPlanetId().toString())))
                .append(Component.newline())
                .append(ColorUtils.color("<gray>Starting region: <yellow><starting>",
                        Placeholder.unparsed("starting", config.getStartingRegion())))
                .append(Component.newline())
                .append(ColorUtils.color(
                        "<gray>Progress: <green>" + unlocked.size() + "<gray>/" + total
                                + " unlocked <dark_gray>• <aqua>" + planet.getRegionUnlockPoints()
                                + " points <dark_gray>• <yellow>" + available
                                + " available <dark_gray>• <red>" + locked + " locked"
                ));

        for (final PlanetRegionLockStatus status : PlanetRegionLockStatus.values()) {
            final List<PlanetRegionConfig> regions = groups.get(status);
            if (regions.isEmpty()) continue;

            final String heading = switch (status) {
                case UNLOCKED -> "<green><bold>✔ Unlocked";
                case AVAILABLE -> "<yellow><bold>◆ Available";
                case LOCKED -> "<red><bold>✖ Locked";
            };
            message.append(Component.newline())
                    .append(Component.newline())
                    .append(ColorUtils.color(heading + "</bold> <dark_gray>(" + regions.size() + ")"));

            for (final PlanetRegionConfig region : regions) {
                final String starting = region.id().equals(config.getStartingRegion())
                        ? " <gold>★ <gray>Starting" : "";
                final String unlocks = region.unlocksRegions().isEmpty()
                        ? "None"
                        : region.unlocksRegions().stream().sorted()
                                .collect(Collectors.joining(", "));

                message.append(Component.newline())
                        .append(ColorUtils.color(
                                "  <dark_gray>• <region> <dark_gray>[<gray><id><dark_gray>]" + starting,
                                Placeholder.component("region", region.displayName()),
                                Placeholder.unparsed("id", region.id())))
                        .append(Component.newline())
                        .append(ColorUtils.color("    <dark_gray>↳ <gray>Unlocks: <white><unlocks>",
                                Placeholder.unparsed("unlocks", unlocks)));
            }
        }

        sender.sendMessage(message.build());
    }

}
