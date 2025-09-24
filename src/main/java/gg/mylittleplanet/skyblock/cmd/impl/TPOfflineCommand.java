package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPOfflineCommand extends UsageCommandTree {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final RemotePlayerManager remotePlayerManager = INSTANCE.getRemotePlayerManager();

    public TPOfflineCommand() {
        super("tpoffline");

        this.withPermission("mlp.admin.command.tpoffline")
                .withAliases("tpo")
                .then(new KnownPlayerNameArgument("player", false)
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            final UUID targetId = playerManager.getPlayerIdByName(targetName);

                            if (Bukkit.getPlayer(targetId) != null || playerManager.getServerByPlayerId(targetId) != null) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLAYER_TPOFFLINE_ONLINE.get()));
                                sounds.get("player-tpoffline-online").play(sender);
                                return;
                            }

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer playerData = playerManager.get(targetId, false);
                                if (playerData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLAYER.get()));
                                    sounds.get("unknown-player").play(sender);
                                    return;
                                }

                                final LocationData lastLoc = playerData.getLastSeenLocation();
                                if (lastLoc == null) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_TPOFFLINE_NO_LOCATION.get(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("player-tpoffline-no-location").play(sender);
                                    return;
                                }

                                // this need to make sure that either the planet is loaded (locally or remotely)
                                // or needs to preload the planet here
                                if (planetWorldManager.isPlanetWorld(lastLoc.worldName())) {
                                    final UUID planetId = playerManager.getPlanetIdForPlayer(targetId);
                                    if (planetManager.has(planetId)) {
                                        // planet is loaded here
                                        sender.teleportAsync(lastLoc.toBukkitLocation());
                                        this.sendMsg(sender, targetName);
                                        return;
                                    }

                                    final String remoteServer = remotePlanetManager.getServerByPlanetId(planetId);
                                    if (remoteServer != null) {
                                        // need to tp to another server
                                        this.sendMsg(sender, targetName);
                                        remotePlayerManager.teleportToRemoteLocation(remoteServer, sender, lastLoc);
                                        return;
                                    } else {
                                        // need to load it here
                                        planetManager.resolveLocalPlanetInstanceAsync(planetId)
                                                .thenAccept(planetInstance -> {
                                                    if (planetInstance == null) {
                                                        sender.sendMessage(ColorUtils.color(
                                                                MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                                                                Placeholder.parsed("player", targetName)
                                                        ));
                                                        sounds.get("player-planet-not-found").play(sender);
                                                        return;
                                                    }
                                                    sender.teleportAsync(lastLoc.toBukkitLocation());
                                                    this.sendMsg(sender, targetName);
                                                })
                                                .exceptionally(ex -> {
                                                    ErrorLog.unexpectedError(sender, "Failed to load planet for teleporting to " + targetName, ex);
                                                    return null;
                                                });
                                        return;
                                    }
                                }

                                sender.teleportAsync(lastLoc.toBukkitLocation());
                                this.sendMsg(sender, targetName);
                            }));
                        })
                );
    }

    private void sendMsg(Player sender, String targetName) {
        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLAYER_TPOFFLINE_SENDER.get(),
                Placeholder.parsed("player", targetName)
        ));
    }
}
