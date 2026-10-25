package com.planetrealms.skyblock.leaderboard.cmd;

import com.planetrealms.commandapi.arguments.DoubleArgument;
import com.planetrealms.commandapi.arguments.IntegerArgument;
import com.planetrealms.commandapi.arguments.LiteralArgument;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.leaderboard.cmd.arg.LeaderboardHologramTypeArgument;
import com.planetrealms.skyblock.leaderboard.cmd.arg.CustomLeaderboardTypeArgument;
import com.planetrealms.skyblock.leaderboard.custom.CustomLeaderboardType;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologram;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramData;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.event.RemotePlayerLeaderboardPointsModifyEvent;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.planetrealms.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminLeaderboardCommand extends PaperUsageCommandTree {
    private final LeaderboardHologramManager leaderboardHologramManager = INSTANCE.getLeaderboardHologramManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminLeaderboardCommand() {
        super("adminleaderboard");

        this.withPermission("pr.admin.command.adminleaderboard")
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("create"),
                        new LeaderboardHologramTypeArgument()
                                .executesPlayer((sender, args) -> {
                                    final Location location = sender.getLocation().clone();
                                    final LeaderboardHologramType type = args.getUnchecked(0);

                                    final LeaderboardHologramData data = new LeaderboardHologramData(
                                            LocationDataParser.fromBukkitLocation(location),
                                            type.name()
                                    );
                                    final LeaderboardHologram hologram = new LeaderboardHologram(data);

                                    if (this.leaderboardHologramManager.add(data, hologram)) {
                                        this.leaderboardHologramManager.saveAction();
                                        sender.sendMessage(ColorUtils.color("<green>Hologram created! Use /adminleaderboard hologram list to see its ID."));
                                    } else
                                        sender.sendMessage(ColorUtils.color("<red>Could not create the hologram. The leaderboard may not be loaded yet."));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("list")
                                .executes((sender, args) -> {
                                    this.listHolograms(sender);
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("remove"),
                        new IntegerArgument("id", 1, Integer.MAX_VALUE)
                                .executes((sender, args) -> {
                                    final int id = args.getUnchecked(0);
                                    final LeaderboardHologram removed = this.leaderboardHologramManager.removeHologram(id);
                                    if (removed == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Unknown hologram ID. Use /adminleaderboard hologram list."));
                                        return;
                                    }

                                    sender.sendMessage(ColorUtils.color(
                                            "<green>Removed hologram #" + id + " (" + removed.getHologramData().leaderboardType() + ")."
                                    ));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("points"),
                        new LiteralArgument("add"),
                        new CustomLeaderboardTypeArgument(),
                        new KnownPlayerNameArgument("player", false),
                        new DoubleArgument("amount")
                                .executes((sender, args) -> {
                                    final CustomLeaderboardType leaderboard = args.getUnchecked(0);
                                    final String targetName = args.getUnchecked(1);
                                    final double pointsToAdd = args.getUnchecked(2);
                                    assert targetName != null;

                                    final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
                                    if (uuid == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                        return;
                                    }

                                    final String leaderboardName = leaderboard.getLeaderboardType();
                                    if (this.addPoints(uuid, leaderboardName, pointsToAdd))
                                        sender.sendMessage(ColorUtils.color("<green>Added " + pointsToAdd + " points in leaderboard " + leaderboardName + " to " + targetName + "!"));
                                    else
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.LEADERBOARDS,
                                                sender,
                                                "An error has occurred while trying to set the points."
                                        );
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("points"),
                        new LiteralArgument("remove"),
                        new CustomLeaderboardTypeArgument(),
                        new KnownPlayerNameArgument("player", false),
                        new DoubleArgument("amount")
                                .executes((sender, args) -> {
                                    final CustomLeaderboardType leaderboard = args.getUnchecked(0);
                                    final String targetName = args.getUnchecked(1);
                                    final double pointsToRemove = args.getUnchecked(2);
                                    assert targetName != null;

                                    final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
                                    if (uuid == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                        return;
                                    }

                                    final String leaderboardName = leaderboard.getLeaderboardType();
                                    if (this.removePoints(uuid, leaderboardName, pointsToRemove))
                                        sender.sendMessage(ColorUtils.color("<green>Removed " + pointsToRemove + " points in leaderboard " + leaderboardName + " from " + targetName + "!"));
                                    else
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.LEADERBOARDS,
                                                sender,
                                                "An error has occurred while trying to set the points."
                                        );
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("points"),
                        new LiteralArgument("set"),
                        new CustomLeaderboardTypeArgument(),
                        new KnownPlayerNameArgument("player", false),
                        new DoubleArgument("amount")
                                .executes((sender, args) -> {
                                    final CustomLeaderboardType leaderboard = args.getUnchecked(0);
                                    final String targetName = args.getUnchecked(1);
                                    final double pointsToSet = args.getUnchecked(2);
                                    assert targetName != null;

                                    final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
                                    if (uuid == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                        return;
                                    }

                                    final String leaderboardName = leaderboard.getLeaderboardType();
                                    if (this.setPoints(uuid, leaderboardName, pointsToSet))
                                        sender.sendMessage(ColorUtils.color("<green>Set " + targetName + "'s points in leaderboard " + leaderboardName + " to " + pointsToSet + "!"));
                                    else
                                        DEBUG_LOGGER.error(
                                                DebugSourceImpl.LEADERBOARDS,
                                                sender,
                                                "An error has occurred while trying to set the points."
                                        );
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("points"),
                        new LiteralArgument("get"),
                        new CustomLeaderboardTypeArgument(),
                        new KnownPlayerNameArgument("player", false)
                                .executes((sender, args) -> {
                                    final CustomLeaderboardType leaderboard = args.getUnchecked(0);
                                    final String targetName = args.getUnchecked(1);
                                    assert targetName != null;

                                    final UUID uuid = this.playerManager.getPlayerIdByName(targetName);
                                    if (uuid == null) {
                                        sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                        return;
                                    }

                                    final String leaderboardName = leaderboard.getLeaderboardType();
                                    sender.sendMessage(ColorUtils.color("<green>" + targetName + " has " + this.getPoints(uuid, leaderboardName) + " points in leaderboard " + leaderboardName + "."));
                                })
                );
    }

    private void listHolograms(@NotNull CommandSender sender) {
        final List<LeaderboardHologram> holograms = this.leaderboardHologramManager.getOrderedHolograms();
        if (holograms.isEmpty()) {
            sender.sendMessage(ColorUtils.color("<gray>No leaderboard holograms have been created."));
            return;
        }

        sender.sendMessage(ColorUtils.color("<gold>Leaderboard holograms <gray>(" + holograms.size() + ")"));
        for (int index = 0; index < holograms.size(); index++) {
            final LeaderboardHologram hologram = holograms.get(index);
            final Location location = LocationDataParser.toBukkitLocation(hologram.getHologramData().locationData());
            final String world = location.getWorld() == null ? "unknown" : location.getWorld().getName();

            sender.sendMessage(ColorUtils.color(
                    "<gray>#" + (index + 1) + " <yellow>" + hologram.getHologramData().leaderboardType()
                            + " <dark_gray>- <white>" + world
                            + " <gray>(" + location.getBlockX() + ", " + location.getBlockY() + ", " + location.getBlockZ() + ")"
            ));
        }

        sender.sendMessage(ColorUtils.color("<gray>Remove with <yellow>/adminleaderboard hologram remove [id]"));
    }

    private boolean setPoints(@NotNull UUID uuid, @NotNull String leaderboard, double value) {
        if (this.playerManager.getPlayerNameById(uuid) == null)
            return false;

        final double prevValue = this.getPoints(uuid, leaderboard);

        final String targetServer = this.playerManager.getServerByPlayerId(uuid);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.postToServerAndWaitForResponse(
                            new RemotePlayerLeaderboardPointsModifyEvent(uuid, leaderboard, prevValue, value),
                            targetServer
                    )
                    .thenAccept(success -> {
                        if (!Boolean.TRUE.equals(success)) {
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.LEADERBOARDS,
                                    String.format("Remote server %s returned false when modifying leaderboard points for player %s", targetServer, uuid)
                            );
                        }
                    })
                    .exceptionally(ex -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.LEADERBOARDS,
                                String.format("Failed to modify leaderboard points for player %s on server %s: %s", uuid, targetServer, ex.getMessage()),
                                ex
                        );
                        return null;
                    });
            return true;
        }

        final PRPlayer player = playerManager.get(uuid, false);
        if (player == null) return false;

        player.setCustomLeaderboardValue(leaderboard, value);

        final Player bukkitPlayer = Bukkit.getPlayer(uuid);
        if (bukkitPlayer == null)
            this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.playerManager.saveValue(player)));

        return true;
    }

    private double getPoints(@NotNull UUID uuid, @NotNull String leaderboard) {
        if (this.playerManager.getPlayerNameById(uuid) == null)
            return -1;

        final RemotePlayerData data = this.playerManager.getRemotePlayerData(uuid, true);
        if (data != null)
            return data.getCustomLeaderboardValue(leaderboard);

        return -1;
    }

    private boolean removePoints(@NotNull UUID uuid, @NotNull String leaderboard, double value) {
        final double points = this.getPoints(uuid, leaderboard);
        if (points < 0 || value > points) return false;

        final double newPoints = Math.max(0.0, points - value);

        return this.setPoints(uuid, leaderboard, newPoints);
    }

    private boolean addPoints(@NotNull UUID uuid, @NotNull String leaderboard, double value) {
        final double balance = this.getPoints(uuid, leaderboard);
        if (balance < 0) return false;

        final double newPoints = balance + value;
        return this.setPoints(uuid, leaderboard, newPoints);
    }
}
