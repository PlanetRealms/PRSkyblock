package gg.mylittleplanet.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.commandapi.arguments.IntegerArgument;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerMessenger;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.util.List;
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

    public AdminPlayerCommand() {
        super("adminplayer");

        this.withPermission("mlp.admin.command.player")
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
                                    return;
                                } else {
                                    final Player bukkitPlayer = Bukkit.getPlayer(targetId);
                                    if (bukkitPlayer != null)
                                        // kick the player to make sure no additional data is saved or used
                                        bukkitPlayer.kick(ColorUtils.color("<red>Your planet data has been purged! Please rejoin to create a new planet."));
                                }

                                try {
                                    slimeLoader.deleteWorld(targetId.toString());
                                } catch (IOException | UnknownWorldException e) {
                                    sender.sendMessage(ColorUtils.color("<red>Failed to purge planet world from the database!"));
                                }

                                final MLPPlayer mlpPlayer = playerManager.get(targetId);

                                mlpPlayer.getMemberPlanets().forEach(planetId -> {
                                    final String remotePlanetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                    // is on different server
                                    if (remotePlanetServer != null)
                                        remotePlanetManager.kickRemotePlanetPlayer(targetId, remotePlanetServer, planetId, targetId);
                                    // is either here or is not loaded anywhere so we can load it here
                                    else {
                                        final PlanetData planetData = planetDataManager.get(planetId);
                                        removePlayerFromPlanetData(
                                                targetId,
                                                planetData
                                        );
                                    }
                                });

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

                                sender.sendMessage(ColorUtils.color("<green>Successfully purged planet world and data and player data for " + targetId + "!"));
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("stars")
                        .withSubcommand(new CommandAPICommand("add")
                                .withArguments(new KnownPlayerNameArgument("player"))
                                .withArguments(new IntegerArgument("stars"))
                                .executes((sender, args) -> {
                                })
                        )
                        .withSubcommand(new CommandAPICommand("remove")
                                .withArguments(new KnownPlayerNameArgument("player"))
                                .withArguments(new IntegerArgument("stars"))
                                .executes((sender, args) -> {
                                })
                        )
                        .withSubcommand(new CommandAPICommand("set")
                                .withArguments(new KnownPlayerNameArgument("player"))
                                .withArguments(new IntegerArgument("stars"))
                                .executes((sender, args) -> {

                                })
                        )
                );
    }
}
