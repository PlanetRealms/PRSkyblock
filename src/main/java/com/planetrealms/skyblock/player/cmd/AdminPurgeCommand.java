package com.planetrealms.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.event.player.UpstreamPlayerPurgeEvent;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.skyblock.hook.husksync.HuskSyncPurgeService;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.PlanetKickCmdExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetPurgeEvent;
import com.planetrealms.skyblock.planet.world.PlanetWorldManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.identity.Identity;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.removePlayerFromPlanetData;

@PRCommand
public class AdminPurgeCommand extends PaperUsageCommandTree {
    private final MongoLoader slimeLoader = INSTANCE.getSlimeLoader();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final HuskSyncPurgeService huskSyncPurgeService = new HuskSyncPurgeService();

    // FIXME DOESN'T DELETE TEH PLANET DATA ("planets" collection) FROM THE MONGO NOR FROM THE LOCAL CACHE OF THE SERVER HOSTING IT. MAYBE NOT EVEN THE REMOTE DATA SAVED?
    public AdminPurgeCommand() {
        super("adminpurge");

        this.withPermission("pr.admin.command.adminpurge")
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
                                    final PRPlayer prPlayer = playerManager.get(targetId, false);

                                    final UUID planetId = prPlayer.getMemberPlanet();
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

                                    prPlayer.getHomes().clear();

                                    final @Nullable String remoteServer = remotePlanetManager.getServerByPlanetId(targetId);

                                    // shutdown the planet. Either locally if loaded here or remotely if loaded on another server
                                    if (remoteServer != null) {
                                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                        remoteEventBus.postToServer(new ForwardPlanetPurgeEvent(targetId), remoteServer);
                                    } else {
                                        planetManager.purgePlanet(targetId);
                                    }

                                    playerManager.purgePlayer(prPlayer);
                                    huskSyncPurgeService.purgeSnapshots(targetId)
                                            .thenAccept(result -> sender.sendMessage(ColorUtils.color(
                                                    "<green>Successfully purged planet world and data and player data for "
                                                            + targetName + " (" + targetId + ")! "
                                                            + "HuskSync snapshots: " + result.succeeded()
                                                            + " succeeded, " + result.failed() + " failed."
                                            )))
                                            .exceptionally(ex -> {
                                                sender.sendMessage(ColorUtils.color(
                                                        "<red>Player purge finished, but HuskSync snapshot cleanup failed: " + ex.getMessage()
                                                ));
                                                return null;
                                            });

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
}
