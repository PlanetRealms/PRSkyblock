package com.planetrealms.skyblock.player.cmd;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.annotation.PRCommand;
import com.planetrealms.protocol.event.player.UpstreamPlayerPurgeEvent;
import com.planetrealms.skyblock.hook.husksync.HuskSyncPurgeService;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetMemberRemoveRequestEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetPurgeRequestEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import com.planetrealms.toolkit.command.tree.PaperUsageCommandTree;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRCommand
public class AdminPurgeCommand extends PaperUsageCommandTree {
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

                                // Ask the proxy to disconnect the player before touching their persistent data.
                                INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlayerPurgeEvent(targetId));

                                taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20, ctx2 -> {
                                    try {
                                        final PRPlayer target = playerManager.get(targetId, false);
                                        if (target == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Unable to load player data for purge."));
                                            return;
                                        }

                                        // The host owns unloading, Slime deletion and the planets document.
                                        if (!this.purgeOwnedPlanet(targetId)) {
                                            sender.sendMessage(ColorUtils.color(
                                                    "<red>Failed to purge the player's planet. Player data was not deleted; inspect the host logs and retry."
                                            ));
                                            return;
                                        }

                                        final UUID memberPlanetId = target.getMemberPlanet();
                                        if (memberPlanetId != null && !memberPlanetId.equals(targetId)
                                                && !this.purgeOtherPlanetMembership(memberPlanetId, targetId)
                                        ) {
                                            sender.sendMessage(ColorUtils.color(
                                                    "<red>Planet deleted, but removal from the player's member planet failed. Player data was not deleted; retry."
                                            ));
                                            return;
                                        }

                                        if (!playerManager.purgePlayerSync(target)) {
                                            sender.sendMessage(ColorUtils.color(
                                                    "<red>Planet deleted, but player data/invite deletion failed. Please check MongoDB and retry."
                                            ));
                                            return;
                                        }

                                        huskSyncPurgeService.purgeSnapshots(targetId)
                                                .thenAccept(result -> sender.sendMessage(ColorUtils.color(
                                                        (result.failed() == 0 ? "<green>" : "<yellow>")
                                                                + "Purged planet and player data for " + targetName
                                                                + " (" + targetId + "). HuskSync snapshots: "
                                                                + result.succeeded() + " succeeded, "
                                                                + result.failed() + " failed."
                                                )))
                                                .exceptionally(ex -> {
                                                    sender.sendMessage(ColorUtils.color(
                                                            "<yellow>Planet and player data purged, but HuskSync cleanup failed: " + ex.getMessage()
                                                    ));
                                                    return null;
                                                });
                                    } catch (Exception ex) {
                                        sender.sendMessage(ColorUtils.color(
                                                "<red>Purge did not finish for " + targetName + ": " + ex.getMessage()
                                                        + ". Check server logs before retrying."
                                        ));
                                    }
                                }));
                            }));
                        })
                );
    }

    /**
     * The hosting server is responsible for shutting down and deleting a planet.
     * Prefer the persisted lock owner over a potentially stale remote snapshot.
     */
    private boolean purgeOwnedPlanet(@NotNull UUID planetId) {
        final String host = this.findPlanetHost(planetId);
        if (host != null && !host.equals(INSTANCE.getServerId())) {
            final Boolean result = INSTANCE.getRemoteEventBus()
                    .postToServerAndWaitForResponse(new RemotePlanetPurgeRequestEvent(planetId), host)
                    .join();
            return Boolean.TRUE.equals(result);
        }
        return planetManager.purgePlanetAsync(planetId).join();
    }

    private boolean purgeOtherPlanetMembership(@NotNull UUID planetId, @NotNull UUID playerId) {
        final String host = this.findPlanetHost(planetId);
        if (host != null && !host.equals(INSTANCE.getServerId())) {
            final Boolean result = INSTANCE.getRemoteEventBus()
                    .postToServerAndWaitForResponse(new RemotePlanetMemberRemoveRequestEvent(planetId, playerId), host)
                    .join();
            return Boolean.TRUE.equals(result);
        }
        return planetDataManager.removeMember(planetId, playerId);
    }

    private @Nullable String findPlanetHost(@NotNull UUID planetId) {
        if (planetManager.has(planetId))
            return INSTANCE.getServerId();

        final PlanetData data = planetDataManager.getDatastore()
                .find(PlanetData.class)
                .filter(Filters.eq("_id", planetId))
                .first();
        if (data != null && data.getLockedBy() != null)
            return data.getLockedBy();

        return remotePlanetManager.getServerByPlanetId(planetId);
    }
}
