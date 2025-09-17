package gg.mylittleplanet.skyblock.cmd.impl;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.world.PlanetWorldManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class TPOfflineCommand extends CommandAPICommand {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlanetWorldManager planetWorldManager = INSTANCE.getPlanetWorldManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    public TPOfflineCommand() {
        super("tpoffline");

        this.withPermission("mlp.admin.command.tpoffline")
                .withAliases("tpo")
                .withArguments(new KnownPlayerNameArgument("player"))
                .executesPlayer((sender, args) -> {
                    final String targetName = args.getUnchecked(0);
                    final UUID targetId = playerManager.getPlayerIdByName(targetName);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        final RemotePlayerData playerData = playerManager.getRemotePlayerData(targetId, true);
                        if (playerData == null) {
                            sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLAYER.get()));
                            sounds.get("unknown-player").play(sender);
                            return;
                        }

                        final LocationData lastLoc = playerData.getLastLocation();
                        if (lastLoc == null) {
                            // FIXME add sound and msg that there is no last known location
                            return;
                        }

                        if (planetWorldManager.isPlanetWorld(lastLoc.worldName())) {
                            final UUID planetId = playerData.getPlanetId();
                            if (planetManager.has(planetId)) {
                                // planet is loaded here
                                sender.teleportAsync(lastLoc.toBukkitLocation());
                                return;
                            }

                            final String remoteServer = remotePlanetManager.getServerByPlanetId(planetId);
                            if (remoteServer != null) {
                                // need to go to another server
                                // FIXME I need to move the player to the other server and them TP them after they are there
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
                                        });
                                return;
                            }
                        }
                    }));
                });
    }
}
