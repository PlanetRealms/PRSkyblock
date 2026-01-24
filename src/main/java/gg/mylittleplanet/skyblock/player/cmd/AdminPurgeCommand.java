package gg.mylittleplanet.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.event.player.UpstreamPlayerPurgeEvent;
import gg.mylittleplanet.protocol.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetKickCmdExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.PaperUsageCommandTree;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.identity.Identity;
import net.william278.husksync.api.HuskSyncAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.removePlayerFromPlanetData;

@MLPCommand
public class AdminPurgeCommand extends PaperUsageCommandTree {
    private final MongoLoader slimeLoader = INSTANCE.getSlimeLoader();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    public AdminPurgeCommand() {
        super("adminpurge");

        this.withPermission("mlp.admin.command.adminpurge")
                .then(new KnownPlayerNameArgument("player", false)
                        .executes((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            assert targetName != null;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                if (targetId == null) {
                                    sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                    return;
                                }

                                INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerPurgeEvent(targetId));

                                taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20, ctx2 -> {
                                    final MLPPlayer mlpPlayer = playerManager.get(targetId, false);

                                    final UUID planetId = mlpPlayer.getMemberPlanet();
                                    if (planetId != null) {
                                        final String remotePlanetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                        // is on different server
                                        if (remotePlanetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(remotePlanetServer, planetId);
                                            PlanetKickCmdExecutor.handlePlayerKick(
                                                    planetId,
                                                    targetId,
                                                    sender.get(Identity.UUID).orElse(null),
                                                    remotePlanetData.getMembersUUIDs(true)
                                            );
                                            remotePlanetManager.kickRemotePlanetMember(targetId, remotePlanetServer, planetId, targetId);
                                        } else {
                                            // is either here or is not loaded anywhere so we can load it here
                                            final PlanetData planetData = planetDataManager.get(planetId, false);
                                            if (planetData != null) {
                                                PlanetKickCmdExecutor.handlePlayerKick(
                                                        planetId,
                                                        targetId,
                                                        sender.get(Identity.UUID).orElse(null),
                                                        planetData.getMembersUUIDs(true)
                                                );
                                                removePlayerFromPlanetData(
                                                        targetId,
                                                        planetData
                                                );
                                            }
                                        }
                                    }

                                    mlpPlayer.getHomes().clear();

                                    final @Nullable String remoteServer = remotePlanetManager.getServerByPlanetId(targetId);

                                    // shutdown the planet. Either locally if loaded here or remotely if loaded on another server
                                    if (remoteServer != null) {
                                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                        // FIXME this is never actually handled :)
                                        remoteEventBus.postToServer(new ForwardPlanetPurgeEvent(targetId), remoteServer);
                                    } else {
                                        planetManager.purgePlanet(targetId);
                                    }

                                    playerManager.purgePlayer(mlpPlayer);
                                    this.purgeHuskSyncData(sender, targetName, targetId);

                                    try {
                                        slimeLoader.deleteWorld(PlanetWorldManager.WORLD_PREFIX + targetId);
                                    } catch (IOException e) {
                                        sender.sendMessage(ColorUtils.color("<red>Failed to purge planet world from the database!"));
                                    } catch (UnknownWorldException e) {
                                        sender.sendMessage(ColorUtils.color("<red>Planet world was not found in the database, it may have already been deleted or never existed."));
                                    }

                                    sender.sendMessage(ColorUtils.color("<green>Successfully purged planet world and data and player data for " + targetName + "(" + targetId + ") !"));
                                }));
                            }));
                        })
                );
    }

    private void purgeHuskSyncData(CommandSender sender, String playerName, UUID playerId) {
        final var huskSyncAPI = HuskSyncAPI.getInstance();
        huskSyncAPI.getUser(playerId).thenAccept(optUser -> {
            if (optUser.isEmpty()) return;
            final var user = optUser.get();
            huskSyncAPI.getSnapshots(user).thenAccept(snapshots ->
                    snapshots.forEach(snapshot ->
                            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    Bukkit.dispatchCommand(
                                            sender,
                                            "userdata delete " + playerName + " " + snapshot.getId()
                                    )
                            ))
                    )
            );
        });
    }
}
