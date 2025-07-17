package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetWarp;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPCommand
public class PlanetCommand extends CommandAPICommand {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PlanetCommand() {
        super("planet");

        this.withSubcommand(new CommandAPICommand("create")
                        .withArguments(new PlanetTemplateArgument())
                        .executesPlayer((sender, args) -> {
                            final String template = args.getUnchecked(0);
                            assert template != null;

                            final UUID playerId = sender.getUniqueId();

                            if (planetManager.has(playerId)) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_ALREADY_EXISTS.getValue()));
                                sounds.get("planet-already-exists").play(sender);
                                return;
                            }

                            final PlanetData planetData = new PlanetData(sender.getUniqueId(), template);
                            planetManager.createNewPlanetInstanceAsync(planetData).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_LOAD_ERROR.getValue()));
                                    sounds.get("planet-load-error").play(sender);
                                    return;
                                }
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.getValue()));
                                sounds.get("planet-creation-success").play(sender);

                                final MLPPlayer player = playerManager.get(sender.getUniqueId());
                                planet.joinPlayer(player);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("home")
                        .withAliases("go")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final String targetServer = remotePlanetManager.getServerByPlanetId(playerId);
                                if (targetServer != null) {
                                    if (!remotePlanetManager.joinRemotePlanet(sender, targetServer, playerId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NOT_CREATED.getValue(),
                                                Placeholder.parsed("player", sender.getName())
                                        ));
                                        return;
                                    }
                                    return;
                                }

                                planetManager.resolveLocalPlanetInstanceAsync(playerId).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    final MLPPlayer player = playerManager.get(playerId);
                                    planet.joinPlayer(player);
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("coop")
                        .executesPlayer((sender, args) -> {
                            final MLPPlayer player = playerManager.get(sender.getUniqueId());

                            if (player.getMemberPlanets().isEmpty()) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NO_COOP.getValue()));
                                sounds.get("planet-no-coop").play(sender);
                                return;
                            }

                            // only supports one coop planet for now
                            final PlanetData data = player.getMemberPlanets().getFirst();
                            final UUID planetId = data.getPlanetId();

                            // If the planet is loaded on a remote server, join it
                            final String remoteServer = remotePlanetManager.getServerByPlanetId(planetId);
                            System.out.println("REMOTE SERVER: " + remoteServer);

                            if (remoteServer != null) {
                                if (!remotePlanetManager.joinRemotePlanet(sender, remoteServer, planetId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_NOT_CREATED.getValue(),
                                            Placeholder.parsed("player", sender.getName())
                                    ));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }
                                return;
                            }

                            planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                planet.joinPlayer(player);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("setwarp")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            planetManager.resolveLocalPlanetInstanceAsync(playerId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                if (!sender.getWorld().equals(planet.getWorldInstance().getBukkitWorld())) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.getValue()));
                                }

                                planet.getPlanetData().setPlanetWarp(
                                        new PlanetWarp(
                                                sender.getLocation().clone()
                                        )
                                );

                                final String planetOwner = playerManager.getPlayerNameById(planet.getPlanetData().getPlanetId());
                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLANET_WARP_SET.getValue(),
                                        Placeholder.parsed("planet_owner", planetOwner != null ? planetOwner : "N/A")
                                ));
                                sounds.get("planet-warp-set").play(sender);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("delwarp")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            planetManager.resolveLocalPlanetInstanceAsync(playerId).thenAccept(planet -> {
                                if (planet == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                planet.getPlanetData().setPlanetWarp(null);
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_WARP_DELETED.getValue()));
                                sounds.get("planet-warp-deleted").play(sender);
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("warp")
                        .withArguments(new KnownPlayerNameArgument("player"))
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            assert targetName != null;

                            System.out.println("TARGET NAME: " + targetName);

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID targetId = playerManager.getPlayerIdByName(targetName);
                                if (targetId == null) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_PLANET_NOT_FOUND.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("player-planet-not-found").play(sender);
                                    return;
                                }

                                System.out.println("REMOTE SERVERS: " + remotePlanetManager.getMap());
                                final String targetServer = remotePlanetManager.getServerByPlanetId(targetId);
                                System.out.println("TARGET SERVER: " + targetServer);

                                // If the planet is loaded on a remote server, warp to it
                                if (targetServer != null) {
                                    if (!remotePlanetManager.warpToRemotePlanet(sender, targetServer, targetId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NO_WARP.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-no-warp").play(sender);
                                    }
                                    return;
                                }

                                // If the planet is not loaded on a remote server try to see if it's loaded on this server
                                // If the planet is not even here it will load it from the database on this server
                                planetManager.resolveLocalPlanetInstanceAsync(targetId).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NOT_CREATED.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    final MLPPlayer player = playerManager.get(sender.getUniqueId());
                                    if (!planet.warpPlayer(player)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NO_WARP.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-no-warp").play(sender);
                                    }
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("invite")
                        .withArguments(new OnlinePlayerNameArgument("player", true))
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            assert targetName != null;

                            final UUID playerId = sender.getUniqueId();
                            final MLPPlayer player = playerManager.get(playerId);

                            if (!planetManager.has(playerId)) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                sounds.get("planet-not-created").play(sender);
                                return;
                            }

                            final MLPPlayer targetPlayer = playerManager.getPlayerByName(targetName);
                            final PlanetData planetData = planetDataManager.get(playerId);

                            if (planetData.getMembers().contains(targetPlayer.getPlayerId())) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_ALREADY_MEMBER.getValue()));
                                sounds.get("planet-already-member").play(sender);
                                return;
                            }

                            if (planetData.getInvites().contains(targetPlayer.getPlayerId())) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_PLAYER_ALREADY_INVITED.getValue()));
                                sounds.get("planet-already-invited").play(sender);
                                return;
                            }
                        })
                );
    }
}
