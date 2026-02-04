package gg.mylittleplanet.skyblock.leaderboard.cmd;

import gg.mylittleplanet.commandapi.arguments.DoubleArgument;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.cmd.arg.AbstractLeaderboardArgument;
import gg.mylittleplanet.skyblock.leaderboard.cmd.arg.CustomLeaderboardTypeArgument;
import gg.mylittleplanet.skyblock.leaderboard.custom.CustomLeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologram;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologramData;
import gg.mylittleplanet.skyblock.leaderboard.hologram.LeaderboardHologramManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerLeaderboardPointsModifyEvent;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.LocationDataParser;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class AdminLeaderboardCommand extends PaperUsageCommandTree {
    private final LeaderboardHologramManager leaderboardHologramManager = INSTANCE.getLeaderboardHologramManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AdminLeaderboardCommand() {
        super("adminleaderboard");

        this.withPermission("mlp.admin.command.adminleaderboard")
                .thenNestedWithUsage(
                        new LiteralArgument("hologram"),
                        new LiteralArgument("create"),
                        new AbstractLeaderboardArgument()
                                .executesPlayer((sender, args) -> {
                                    final Location location = sender.getLocation().clone();
                                    final AbstractLeaderboard leaderboard = args.getUnchecked(0);

                                    final LeaderboardHologramData data = new LeaderboardHologramData(
                                            LocationDataParser.fromBukkitLocation(location),
                                            leaderboard.getLeaderboardName()
                                    );
                                    final LeaderboardHologram hologram = new LeaderboardHologram(data);

                                    this.leaderboardHologramManager.add(data, hologram);
                                    sender.sendMessage(ColorUtils.color("<green>Hologram created!"));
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
                                        ErrorLog.unexpectedError(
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
                                        ErrorLog.unexpectedError(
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
                                        ErrorLog.unexpectedError(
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

    private boolean setPoints(@NotNull UUID uuid, @NotNull String leaderboard, double value) {
        if (this.playerManager.getPlayerNameById(uuid) == null)
            return false;

        final double prevValue = this.getPoints(uuid, leaderboard);

        final String targetServer = this.playerManager.getServerByPlayerId(uuid);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.postToServer(new RemotePlayerLeaderboardPointsModifyEvent(uuid, leaderboard, prevValue, value), targetServer);
            return true;
        }

        final MLPPlayer player = playerManager.get(uuid, false);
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