package gg.mylittleplanet.skyblock.player.cmd;

import com.infernalsuite.asp.api.exceptions.UnknownWorldException;
import com.infernalsuite.asp.loaders.mongo.MongoLoader;
import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.messaging_channel.PluginMessagingChannel;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.william278.husksync.api.HuskSyncAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.removePlayerFromPlanetData;

@MLPCommand
public class AdminPurgeCommand extends UsageCommandTree {
    private final MongoLoader slimeLoader = INSTANCE.getSlimeLoader();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PluginMessagingChannel pluginMessagingChannel = INSTANCE.getPluginMessagingChannel();

    public AdminPurgeCommand() {
        super("adminpurge");

        this.withPermission("mlp.admin.command.adminpurge")
                .thenNestedWithUsage(
                        new LiteralArgument("player"),
                        new KnownPlayerNameArgument("player", false)
                                .executes((sender, args) -> {
                                    final String targetName = args.getUnchecked(0);
                                    assert targetName != null;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                        if (targetId == null) {
                                            sender.sendMessage(ColorUtils.color("<red>Player not found in the database!"));
                                            return;
                                        }

                                        final Set<UUID> planetMembers = planetManager.getPlanetMembers(targetId, false);
                                        final List<UUID> toKick = new ArrayList<>();
                                        if (planetMembers != null)
                                            toKick.addAll(planetMembers);
                                        toKick.add(targetId);

                                        if (!this.hasEnoughPlayersToProxyKick(toKick)) {
                                            sender.sendMessage(ColorUtils.color(
                                                    "<red>Not enough players online to proxy kick the target player and all planet members!"
                                            ));
                                            return;
                                        }

                                        final List<UUID> kicked = new ArrayList<>();
                                        if (!this.playerKicked(sender, targetId, targetName, kicked)) return;
                                        kicked.add(targetId);

                                        if (planetMembers != null) {
                                            planetMembers.forEach(memberId -> {
                                                final String memberName = playerManager.getPlayerNameByIdSafe(memberId);
                                                if (this.playerKicked(sender, memberId, memberName, kicked))
                                                    kicked.add(memberId);
                                            });
                                        }

                                        taskScheduler.schedule(Tasks.laterAsync(INSTANCE, 20, ctx2 -> {
                                            final MLPPlayer mlpPlayer = playerManager.get(targetId, false);

                                            final UUID planetId = mlpPlayer.getMemberPlanet();
                                            if (planetId != null) {
                                                final String remotePlanetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                                // is on different server
                                                if (remotePlanetServer != null)
                                                    remotePlanetManager.kickRemotePlanetMember(targetId, remotePlanetServer, planetId, targetId);
                                                else {
                                                    // is either here or is not loaded anywhere so we can load it here
                                                    final PlanetData planetData = planetDataManager.get(planetId, false);
                                                    if (planetData != null)
                                                        removePlayerFromPlanetData(
                                                                targetId,
                                                                planetData
                                                        );
                                                }
                                            }

                                            mlpPlayer.getHomes().clear();

                                            final @Nullable String remoteServer = remotePlanetManager.getServerByPlanetId(targetId);

                                            // shutdown the planet. Either locally if loaded here or remotely if loaded on another server
                                            if (remoteServer != null) {
                                                remotePlanetManager.purgeRemotePlanet(targetId, remoteServer);
                                            } else {
                                                planetManager.purgePlanet(targetId);
                                            }

                                            playerManager.purgePlayer(mlpPlayer);
                                            this.purgeHuskSyncData(targetName, targetId);

                                            try {
                                                slimeLoader.deleteWorld(PlanetWorldManager.WORLD_PREFIX + targetId);
                                            } catch (IOException | UnknownWorldException e) {
                                                sender.sendMessage(ColorUtils.color("<red>Failed to purge planet world from the database!"));
                                                e.printStackTrace();
                                            }

                                            sender.sendMessage(ColorUtils.color("<green>Successfully purged planet world and data and player data for " + targetName + "(" + targetId + ") !"));
                                        }));
                                    }));
                                })
                );
    }

    private boolean playerKicked(CommandSender sender, UUID targetId, String targetName, List<UUID> alreadyKicked) {
        if (!playerManager.isOnline(targetId)) return true;

        final Player proxy = Bukkit.getOnlinePlayers().stream()
                .filter(p -> !alreadyKicked.contains(p.getUniqueId()))
                .findFirst()
                .orElse(null);

        if (proxy == null) {
            sender.sendMessage(ColorUtils.color(
                    "<red>Need at least one other player online on this server (not already used) to send the data purge request!"
            ));
            return false;
        }

        pluginMessagingChannel.kickPlayer(
                proxy,
                targetName,
                ColorUtils.color("<red>Your data has been purged")
        );
        return true;
    }

    // FIXME this needs to improve! Because one player can kick all and then himself just fine,
    //  we just need to make sure he gets kicked last
    private boolean hasEnoughPlayersToProxyKick(List<UUID> toKick) {
        return Bukkit.getOnlinePlayers().stream()
                .anyMatch(p -> !toKick.contains(p.getUniqueId()));
    }

    private void purgeHuskSyncData(String playerName, UUID playerId) {
        final var huskSyncAPI = HuskSyncAPI.getInstance();
        huskSyncAPI.getUser(playerId).thenAccept(optUser -> {
            if (optUser.isEmpty()) return;
            final var user = optUser.get();
            huskSyncAPI.getSnapshots(user).thenAccept(snapshots ->
                    snapshots.forEach(snapshot ->
                            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                    Bukkit.dispatchCommand(
                                            Bukkit.getConsoleSender(),
                                            "userdata delete " + playerName + " " + snapshot.getId()
                                    )
                            ))
                    )
            );
        });
    }
}
