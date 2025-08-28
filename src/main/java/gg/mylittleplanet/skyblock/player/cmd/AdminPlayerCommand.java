package gg.mylittleplanet.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerMessenger;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCommand.removePlayerFromPlanetData;

@MLPCommand
public class AdminPlayerCommand extends CommandAPICommand {
    private final MongoLoader slimeLoader = INSTANCE.getSlimeLoader();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final RemoteServerMessenger remoteServerMessenger = INSTANCE.getRemoteServerMessenger();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

    public AdminPlayerCommand() {
        super("adminplayer");

        final CommandAPICommand command = this.withPermission("mlp.admin.command.player")
                .withSubcommand(new CommandAPICommand("purge")
                        .withArguments(new KnownPlayerNameArgument("player"))
                        .executes((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            assert targetName != null;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                if (targetId == null) {
                                    sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                    return;
                                }

                                this.kickPlayer(sender, targetId, targetName);

                                final Set<UUID> planetMembers = planetManager.getPlanetMembers(targetId, false);
                                if (planetMembers != null) {
                                    planetManager.getPlanetMembers(targetId, false).forEach(memberId -> {
                                        final String memberName = playerManager.getPlayerNameById(memberId);
                                        this.kickPlayer(sender, memberId, memberName != null ? memberName : "Unknown Player");
                                    });
                                }

                                taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20, ctx2 -> {
                                    final MLPPlayer mlpPlayer = playerManager.get(targetId, false);

                                    final UUID planetId = mlpPlayer.getMemberPlanet();
                                    if (planetId != null) {
                                        final String remotePlanetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                        // is on different server
                                        if (remotePlanetServer != null)
                                            remotePlanetManager.kickRemotePlanetPlayer(targetId, remotePlanetServer, planetId, targetId);
                                        else {
                                            // is either here or is not loaded anywhere so we can load it here
                                            final PlanetData planetData = planetDataManager.get(planetId, false);
                                            removePlayerFromPlanetData(
                                                    targetId,
                                                    planetData
                                            );
                                        }
                                    }

                                    mlpPlayer.getHomes().clear();

                                    playerManager.remove(targetId);
                                    planetManager.remove(targetId);
                                    planetDataManager.remove(targetId);
                                    planetInvitesManager.getInvitesForSender(targetId).forEach(invite ->
                                            planetInvitesManager.removeValue(invite.getPlanetId(), invite)
                                    );
                                    planetInvitesManager.getInvitesForRecipient(targetId).forEach(invite ->
                                            planetInvitesManager.removeValue(invite.getPlanetId(), invite)
                                    );

                                    playerManager.saveAction();
                                    planetDataManager.saveAction();
                                    planetInvitesManager.saveAction();

                                    try {
                                        slimeLoader.deleteWorld(targetId.toString());
                                    } catch (IOException | UnknownWorldException e) {
                                        sender.sendMessage(ColorUtils.color("<red>Failed to purge planet world from the database!"));
                                    }

                                    sender.sendMessage(ColorUtils.color("<green>Successfully purged planet world and data and player data for " + targetName + "(" + targetId + ") !"));
                                }));
                            }));
                        })
                );

        for (MLPEconomyType economyType : MLPEconomyType.values()) { // register all economy commands
              command.withSubcommand(new CommandAPICommand(economyType.name().toLowerCase())
                    .withSubcommand(new CommandAPICommand("add")
                            .withArguments(new KnownPlayerNameArgument("player"))
                            .withArguments(new LongArgument("amount"))
                            .executes((sender, args) -> {
                                final String targetName = args.getUnchecked(0);
                                final long balanceToAdd = args.getUnchecked(1);
                                assert targetName != null;

                                final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                if (uuid == null) {
                                    sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                    return;
                                }

                                if (economyType.setBalance(uuid, economyType.getBalance(uuid) + balanceToAdd))
                                    sender.sendMessage(ColorUtils.color("<green>Added " + balanceToAdd + " " + economyType.name().toLowerCase() + " to " + targetName + "!"));
                                else
                                    ErrorLog.unexpectedError(sender, "An error has occurred while trying to set the balance.");
                            })
                    )
                    .withSubcommand(new CommandAPICommand("remove")
                            .withArguments(new KnownPlayerNameArgument("player"))
                            .withArguments(new LongArgument("amount"))
                            .executes((sender, args) -> {
                                final String targetName = args.getUnchecked(0);
                                final long balanceToRemove = args.getUnchecked(1);
                                assert targetName != null;

                                final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                if (uuid == null) {
                                    sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                    return;
                                }

                                final long balanceToSet = Math.max(0, economyType.getBalance(uuid) - balanceToRemove);
                                if (economyType.setBalance(uuid, balanceToSet))
                                    sender.sendMessage(ColorUtils.color("<green>Removed " + balanceToRemove + " " + economyType.name().toLowerCase() + " from " + targetName + "!"));
                                else
                                    ErrorLog.unexpectedError(sender, "An error has occurred while trying to set the balance.");
                            })
                    )
                    .withSubcommand(new CommandAPICommand("set")
                            .withArguments(new KnownPlayerNameArgument("player"))
                            .withArguments(new LongArgument("amount", 0))
                            .executes((sender, args) -> {
                                final String targetName = args.getUnchecked(0);
                                final long balanceToSet = args.getUnchecked(1);
                                assert targetName != null;

                                final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                if (uuid == null) {
                                    sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                    return;
                                }

                                if (economyType.setBalance(uuid, balanceToSet))
                                    sender.sendMessage(ColorUtils.color("<green>Set " + targetName + "'s " + economyType.name().toLowerCase() + " to " + balanceToSet + "!"));
                                else
                                    ErrorLog.unexpectedError(sender, "An error has occurred while trying to set the balance.");
                            })
                    )
                    .withSubcommand(new CommandAPICommand("get")
                            .withArguments(new KnownPlayerNameArgument("player"))
                            .executes((sender, args) -> {
                                final String targetName = args.getUnchecked(0);
                                assert targetName != null;

                                final UUID uuid = playerManager.getPlayerIdByName(targetName);
                                if (uuid == null) {
                                    sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                    return;
                                }

                                sender.sendMessage(ColorUtils.color("<green>" + targetName + " has " + economyType.getBalance(uuid) + " " + economyType.name().toLowerCase() + "."));
                            })
                    )
            );
        }

    }

    private void kickPlayer(CommandSender sender, UUID targetId, String targetName) {
        final String remotePlayerServer = playerManager.getServerByPlayerId(targetId);
        if (remotePlayerServer != null && !remotePlayerServer.equals(INSTANCE.getServerId())) {
            if (Bukkit.getOnlinePlayers().isEmpty()) {
                sender.sendMessage(ColorUtils.color(
                        "<red>Need at least one player online on this server to send the data purge request over to the remote server!"
                ));
                return;
            }
            final Player anyPlayer = List.copyOf(Bukkit.getOnlinePlayers()).getFirst();
            remoteServerMessenger.kickPlayer(
                    anyPlayer,
                    targetName,
                    ColorUtils.color("<red>Your data has been purged")
            );
        } else {
            final Player bukkitPlayer = Bukkit.getPlayer(targetId);
            if (bukkitPlayer != null) {
                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                        // kick the player to make sure no additional data is saved or used
                        bukkitPlayer.kick(ColorUtils.color("<red>Your planet data has been purged! Please rejoin to create a new planet."))
                ));
            }
        }
    }
}
