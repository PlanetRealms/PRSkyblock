package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetMemberArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetReceivedInvitationArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetSentInvitationArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetWarp;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.planet.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.player.*;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.cmd.arg.OnlinePlayerNameArgument;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.NumberUtils;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Slf4j
@MLPCommand
public class PlanetCommand extends CommandAPICommand {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final String serverId = INSTANCE.getServerId();
    private final Logger logger = INSTANCE.getLogger();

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
                                    sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                    sounds.get("unexpected-error").play(sender);
                                    return;
                                }
                                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.getValue()));
                                sounds.get("planet-creation-success").play(sender);

                                final MLPPlayer player = playerManager.get(sender.getUniqueId());
                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                        planet.joinPlayer(player)
                                ));
                            });
                        })
                )
                .withSubcommand(new CommandAPICommand("home")
                        .withAliases("go")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                System.out.println("MEMBERS PLANETS: " + player.getMemberPlanets());
                                final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
                                final UUID planetId = memberPlanetExists
                                        ? player.getMemberPlanets().getFirst().getPlanetId()
                                        : playerId;

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    if (!remotePlanetManager.joinRemotePlanet(sender, targetServer, planetId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NOT_CREATED.getValue(),
                                                Placeholder.parsed("player", sender.getName())
                                        ));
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

                                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                            planet.joinPlayer(player)
                                    ));
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("setwarp")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
                                final UUID planetId = memberPlanetExists
                                        ? player.getMemberPlanets().getFirst().getPlanetId()
                                        : playerId;

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.getValue()));
                                    return;
                                }

                                planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    if (!sender.getWorld().equals(planet.getWorldInstance().getBukkitWorld())) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.getValue()));
                                        return;
                                    }

                                    final Location planetWarpLoc = sender.getLocation().clone();
                                    planetWarpLoc.setX(NumberUtils.roundBy(planetWarpLoc.getX(), 1));
                                    planetWarpLoc.setY(NumberUtils.roundBy(planetWarpLoc.getY(), 1));
                                    planetWarpLoc.setZ(NumberUtils.roundBy(planetWarpLoc.getZ(), 1));

                                    final PlanetWarp planetWarp = new PlanetWarp(planetWarpLoc);
                                    planet.getPlanetData().setPlanetWarp(planetWarp);

                                    final String planetOwnerName = playerManager.getPlayerNameById(planetId);
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_WARP_SET.getValue(),
                                            Placeholder.parsed("planet_owner", planetOwnerName),
                                            Placeholder.parsed("x", String.valueOf(planetWarpLoc.getX())),
                                            Placeholder.parsed("y", String.valueOf(planetWarpLoc.getY())),
                                            Placeholder.parsed("z", String.valueOf(planetWarpLoc.getZ()))
                                    ));
                                    sounds.get("planet-warp-set").play(sender);

                                    notifyMembersAboutWarpSet(planet.getPlanetData().getMembers(true), playerId, planetWarp);

                                    // Notify members on remote servers about the warp set
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetPlayerSetWarpEvent(
                                            RemotePlanetData.of(planet),
                                            playerId,
                                            planetWarp
                                    ));
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("delwarp")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
                                final UUID planetId = memberPlanetExists
                                        ? player.getMemberPlanets().getFirst().getPlanetId()
                                        : playerId;

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    if (!remotePlanetManager.deleteRemotePlanetWarp(sender, targetServer, planetId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NO_WARP.getValue(),
                                                Placeholder.parsed("player", sender.getName())
                                        ));
                                        sounds.get("planet-no-warp").play(sender);
                                        return;
                                    } else {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_WARP_DELETED.getValue(),
                                                Placeholder.parsed("player", sender.getName())
                                        ));
                                        sounds.get("planet-warp-deleted").play(sender);

                                        // the data will never be modified here so we should be good
                                        final PlanetData planetData = planetDataManager.get(planetId);
                                        notifyMembersAboutWarpDeleted(planetData.getMembers(true), playerId);
                                    }
                                    return;
                                }

                                planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_WARP_DELETED.getValue()));
                                    sounds.get("planet-warp-deleted").play(sender);

                                    handleWarpDelete(planet.getPlanetData(), playerId);

                                    // Notify members on remote servers about the warp deletion
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetPlayerDeletedWarpEvent(
                                            RemotePlanetData.of(planet),
                                            playerId,
                                            serverId
                                    ));
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("warp")
                        .withArguments(new KnownPlayerNameArgument("player"))
                        .executesPlayer((sender, args) -> {
                            final String targetName = args.getUnchecked(0);
                            assert targetName != null;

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

                                final String targetServer = remotePlanetManager.getServerByPlanetId(targetId);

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
                                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                        if (handlePlayerWarp(player, planet, targetName)) {
                                            final PlanetData planetData = planet.getPlanetData();

                                            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                            remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                                                    RemotePlanetData.of(planetData),
                                                    player.getPlayerId(),
                                                    INSTANCE.getServerId()
                                            ));
                                        }
                                    }));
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

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
                                final PlanetData planetData = memberPlanetExists
                                        ? player.getMemberPlanets().getFirst()
                                        : planetDataManager.get(playerId);

                                if (planetData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                final UUID planetId = planetData.getPlanetId();
                                final UUID senderId = sender.getUniqueId();

                                final MLPPlayer targetPlayer = playerManager.getPlayerByName(targetName);
                                final UUID targetPlayerId = targetPlayer.getPlayerId();

                                if (planetData.getMembers().contains(targetPlayerId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_INVITE_ALREADY_MEMBER.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-invite-already-member").play(sender);
                                    return;
                                }

                                if (targetPlayerId.equals(planetId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_INVITE_OWNER.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-invite-owner").play(sender);
                                    return;
                                }

                                final List<PlanetInvite> planetInvites = planetInvitesManager.get(planetId);
                                if (planetInvites != null && planetInvites.stream()
                                        .anyMatch(planetInvite -> planetInvite.getRecipientId().equals(targetPlayerId))
                                ) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_INVITE_ALREADY_INVITED.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-invite-already-invited").play(sender);
                                    return;
                                }

                                final PlanetInvite invite = new PlanetInvite(
                                        new ObjectId(),
                                        System.currentTimeMillis(),
                                        System.currentTimeMillis() + (PlanetConfig.PlanetInvite.EXPIRE_TIME.getValue() * 1000),
                                        planetId,
                                        playerId,
                                        targetPlayerId
                                );

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    if (remotePlanetManager.inviteRemotePlanetPlayer(sender, targetServer, planetId, invite)) {
                                        notifySenderAndRecipientAboutInviteSent(
                                                senderId,
                                                targetPlayerId,
                                                planetId
                                        );

                                        notifyMembersAboutInviteSent(
                                                planetData.getMembers(true),
                                                playerId,
                                                targetName
                                        );
                                    } else {
                                        // should never happen, but just in case
                                        sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                        logger.severe("Failed to send invite to remote server for planet: " + planetId + " for player: " + targetPlayerId);
                                    }
                                    return;
                                }

                                handleInviteSend(
                                        planetData.getMembers(true),
                                        invite
                                );

                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerInviteSentEvent(
                                        RemotePlanetData.of(planetData),
                                        playerId,
                                        invite,
                                        serverId
                                ));
                            }));
                        })
                )
                // FIXME this works the other way. It rejects the invite but instead it should be the sender
                //   reverting the invite
                .withSubcommand(new CommandAPICommand("deinvite")
                        .withArguments(new PlanetSentInvitationArgument())
                        .executesPlayer((sender, args) -> {
                            final PlanetInvite invite = args.getUnchecked(0);
                            assert invite != null;

                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
                                final PlanetData planetData = memberPlanetExists
                                        ? player.getMemberPlanets().getFirst()
                                        : planetDataManager.get(playerId);

                                if (planetData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                final UUID planetId = planetData.getPlanetId();
                                final UUID targetPlayerId = invite.getSenderId();
                                final String targetName = playerManager.getPlayerNameById(targetPlayerId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    if (!remotePlanetManager.deInviteRemotePlanetPlayer(sender, targetServer, planetId, invite)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-invite-not-found").play(sender);
                                        return;
                                    } else {
                                        notifySenderAboutInviteRemove(
                                                playerId,
                                                targetPlayerId
                                        );

                                        notifyMembersAboutInviteRemove(
                                                planetData.getMembers(true),
                                                playerId,
                                                targetName
                                        );
                                    }
                                    return;
                                }

                                if (handleDeInvite(invite, planetData.getMembers(true))) {
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                                            RemotePlanetData.of(planetData),
                                            playerId,
                                            invite,
                                            serverId
                                    ));
                                }
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("join")
                        .withArguments(new PlanetReceivedInvitationArgument())
                        .executesPlayer((sender, args) -> {
                            final PlanetInvite planetInvite = args.getUnchecked(0);
                            assert planetInvite != null;
                            final UUID planetId = planetInvite.getPlanetId();

                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final PlanetData planetData = planetDataManager.get(planetId);
                                if (planetData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLANET.getValue()));
                                    sounds.get("unknown-planet").play(sender);
                                    return;
                                }

                                final MLPPlayer player = playerManager.get(playerId);

                                // the planet data instance in the planet object will be modified on the remote server
                                player.getMemberPlanets().add(planetData);
                                playerManager.saveValue(player);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    if (!remotePlanetManager.acceptRemotePlanetInvite(planetInvite)) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLANET.getValue()));
                                        sounds.get("unknown-planet").play(sender);
                                        return;
                                    } else {
                                        final String planetOwnerName = playerManager.getPlayerNameById(planetId);
                                        notifySenderAboutInviteAccept(
                                                playerId,
                                                planetOwnerName
                                        );

                                        notifyMembersAboutInviteAccept(
                                                planetData.getMembers(true),
                                                playerId,
                                                planetOwnerName
                                        );
                                    }
                                    return;
                                }

                                if (handleInviteAccept(planetData, planetInvite)) {
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetPlayerInviteAcceptEvent(
                                            RemotePlanetData.of(planetData),
                                            playerId,
                                            planetInvite
                                    ));
                                }
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("leave")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                if (player.getMemberPlanets().isEmpty()) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NO_COOP.getValue()));
                                    sounds.get("planet-no-coop").play(sender);
                                    return;
                                }

                                final PlanetData planetData = player.getMemberPlanets().getFirst();
                                final UUID planetId = planetData.getPlanetId();
                                final String planetOwnerName = playerManager.getPlayerNameById(planetId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                player.getMemberPlanets().remove(planetData);
                                playerManager.saveValue(player);

                                // If the planet is loaded on a remote server make sure to modify the data there
                                if (targetServer != null) {
                                    if (remotePlanetManager.leaveRemovePlanet(sender, planetId)) {
                                        notifySenderAboutPlanetLeave(playerId, planetOwnerName);
                                        notifyMembersAboutPlanetLeave(
                                                planetData.getMembers(true),
                                                playerId,
                                                planetOwnerName
                                        );
                                    } else {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                        sounds.get("unexpected-error").play(sender);
                                        logger.severe("Failed to leave remote planet " + planetId + " for player " + playerId);
                                    }
                                    return;
                                }

                                handlePlayerLeavePlanet(planetData, playerId);

                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerLeaveEvent(
                                        RemotePlanetData.of(planetData),
                                        playerId
                                ));

                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                    final World spawnWorld = Bukkit.getWorld(WorldManagerConfig.SPAWN_WORLD_NAME.getValue());
                                    sender.teleportAsync(spawnWorld.getSpawnLocation());
                                }));
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("kick")
                        .withArguments(new PlanetMemberArgument(false))
                        .executesPlayer((sender, args) -> {
                            final UUID targetId = args.getUnchecked(0);
                            assert targetId != null;

                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final boolean memberPlanetExists = !player.getMemberPlanets().isEmpty();
                                final PlanetData planetData = memberPlanetExists
                                        ? player.getMemberPlanets().getFirst()
                                        : planetDataManager.get(playerId);
                                final UUID planetId = planetData.getPlanetId();

                                if (planetId.equals(targetId)) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_KICK_OWNER.getValue()));
                                    sounds.get("planet-kick-owner").play(sender);
                                    return;
                                }

                                final String targetName = playerManager.getPlayerNameById(targetId);
                                // FIXME I'm getting this as true
                                if (!planetData.getMembers().contains(playerId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_PLAYER_NOT_MEMBER.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-player-not-member").play(sender);
                                    return;
                                }

                                final boolean targetOnlineOnRemote = playerManager.getServerByPlayerId(targetId) != null;

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    if (remotePlanetManager.kickRemotePlanetPlayer(sender, targetServer, planetId, targetId)) {
                                        notifySenderAboutPlayerKick(sender, planetId, targetId);
                                        notifyMembersAboutPlayerKick(
                                                planetData.getMembers(true),
                                                playerId,
                                                targetName
                                        );
                                        notifyKickedPlayerAboutKick(
                                                targetId,
                                                planetData.getPlanetId()
                                        );
                                    } else {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                        sounds.get("unexpected-error").play(sender);
                                        logger.severe("Failed to kick player " + targetId + " from remote planet " + planetId);
                                    }
                                }

                                if (targetOnlineOnRemote) return;

                                removePlayerFromPlayerData(
                                        targetId,
                                        planetData
                                );

                                removePlayerFromPlanetData(
                                        targetId,
                                        planetData
                                );

                                notifySenderAboutPlayerKick(sender, planetId, targetId);
                                notifyKickedPlayerAboutKick(
                                        targetId,
                                        planetData.getPlanetId()
                                );
                                notifyMembersAboutPlayerKick(
                                        planetData.getMembers(true),
                                        playerId,
                                        targetName
                                );
                            }));
                        })
                );
    }

    public static void notifyMembersAboutWarpSet(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull PlanetWarp planetWarp
    ) {
        final Location planetWarpLoc = planetWarp.location();

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_SET_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("x", String.valueOf(planetWarpLoc.getX())),
                            Placeholder.parsed("y", String.valueOf(planetWarpLoc.getY())),
                            Placeholder.parsed("z", String.valueOf(planetWarpLoc.getZ()))
                    ));
                    sounds.get("planet-warp-set-notify-members").play(onlineMember);
                });
    }

    public static void notifyMembersAboutWarpDeleted(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_DELETED_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName)
                    ));
                    sounds.get("planet-warp-deleted-notify-members").play(onlineMember);
                });
    }

    public static void handleWarpDelete(PlanetData planetData, UUID callerId) {
        planetData.setPlanetWarp(null);

        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
        planetDataManager.saveValue(planetData);

        notifyMembersAboutWarpDeleted(planetData.getMembers(true), callerId);
    }

    public static void notifyMembersAboutWarpUse(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_USE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName)
                    ));
                    sounds.get("planet-warp-use-notify-members").play(onlineMember);
                });
    }

    public static boolean handlePlayerWarp(
            @NotNull MLPPlayer player,
            @NotNull PlanetInstance planet,
            @NotNull String targetName
    ) {
        final Player bukkitPlayer = player.getOnlinePlayer();
        if (bukkitPlayer == null || !bukkitPlayer.isOnline()) return false;

        final MLPSounds sounds = INSTANCE.getSounds();

        if (!planet.warpPlayer(player)) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_NO_WARP.getValue(),
                    Placeholder.parsed("player", targetName)
            ));

            sounds.get("planet-no-warp").play(bukkitPlayer);
            return false;
        } else {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_USE.getValue(),
                    Placeholder.parsed("player", targetName)
            ));
            sounds.get("planet-warp-use").play(bukkitPlayer);

            notifyMembersAboutWarpUse(planet.getPlanetData().getMembers(true), player.getPlayerId());
            return true;
        }
    }

    public static void notifyMembersAboutInviteSent(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("invited_player", targetName)
                    ));
                    sounds.get("planet-invite-notify-members").play(onlineMember);
                });
    }

    public static void notifySenderAndRecipientAboutInviteSent(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId,
            @NotNull UUID planetId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String targetName = playerManager.getPlayerNameById(targetPlayerId);

        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        final String planetOwnerName = playerManager.getPlayerNameById(planetId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final String senderName = playerManager.getPlayerNameById(senderId);
        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);

        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_SUCCESS.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName),
                    Placeholder.parsed("player", targetName)
            ));

            sounds.get("planet-invite-success").play(senderBukkitPlayer);
        }

        final Player targetBukkitPlayer = Bukkit.getPlayer(targetPlayerId);
        if (targetBukkitPlayer != null && targetBukkitPlayer.isOnline()) {
            targetBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_RECEIVED.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName),
                    Placeholder.parsed("sender", senderName)
            ));
            sounds.get("planet-invite-received").play(targetBukkitPlayer);
        }
    }

    public static void handleInviteSend(
            @NotNull Set<UUID> members,
            @NotNull PlanetInvite invite
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID senderId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        planetInvitesManager.addToList(planetId, invite);

        notifySenderAndRecipientAboutInviteSent(
                senderId,
                targetPlayerId,
                planetId
        );

        final String targetName = INSTANCE.getPlayerManager().getPlayerNameById(targetPlayerId);
        notifyMembersAboutInviteSent(
                members,
                senderId,
                targetName
        );

        planetInvitesManager.saveAction();
    }

    public static void notifyMembersAboutInviteRemove(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_DEINVITE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("invited_player", targetName)
                    ));
                    sounds.get("planet-deinvite-notify-members").play(onlineMember);
                });
    }

    public static void notifySenderAboutInviteRemove(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String targetName = playerManager.getPlayerNameById(targetPlayerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);

        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_DEINVITE_SUCCESS.getValue(),
                    Placeholder.parsed("player", targetName)
            ));

            sounds.get("planet-deinvite-success").play(senderBukkitPlayer);
        }
    }

    public static boolean handleDeInvite(PlanetInvite invite, Set<UUID> members) {
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = invite.getPlanetId();
        final UUID inviteRecipientId = invite.getRecipientId();

        final MLPSounds sounds = INSTANCE.getSounds();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);

        if (!planetInvitesManager.removeFromList(planetId, inviteRecipientId)) {
            final Player sender = Bukkit.getPlayer(inviteSenderId);
            if (sender != null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                        Placeholder.parsed("player", inviteRecipientName)
                ));
                sounds.get("planet-invite-not-found").play(sender);
            }
            return false;
        }

        notifySenderAboutInviteRemove(
                inviteSenderId,
                inviteRecipientId
        );

        notifyMembersAboutInviteRemove(
                members,
                inviteSenderId,
                inviteRecipientName
        );

        return true;
    }

    public static void notifyMembersAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID inviteSenderId,
            @NotNull String planetOwnerName
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(inviteSenderId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(inviteSenderId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_JOIN_SUCCESS_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("planet_owner", planetOwnerName)
                    ));
                    sounds.get("planet-join-success-notify-members").play(onlineMember);
                });
    }

    public static void notifySenderAboutInviteAccept(
            @NotNull UUID senderId,
            @NotNull String planetOwnerName
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_JOIN_SUCCESS.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            sounds.get("planet-join-success").play(senderBukkitPlayer);
        }
    }

    public static boolean handleInviteAccept(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        final UUID playerId = invite.getRecipientId();
        final Player sender = Bukkit.getPlayer(playerId);
        final UUID planetId = planetData.getPlanetId();

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

        final MLPSounds sounds = INSTANCE.getSounds();

        final String planetOwnerName = playerManager.getPlayerNameById(planetId);

        if (planetInvitesManager.removeFromList(planetId, invite.getRecipientId())) {
            notifySenderAboutInviteAccept(playerId, planetOwnerName);

            notifyMembersAboutInviteAccept(planetData.getMembers(true), playerId, planetOwnerName);

            planetData.getMembers().add(invite.getRecipientId());

            planetDataManager.saveValue(planetData);

            planetInvitesManager.saveAction();
            return true;
        } else {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_NOT_FOUND.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            sounds.get("planet-invite-not-found").play(sender);
            INSTANCE.getLogger().severe("Failed to remove invite for planet: " + planetId + " for player: " + playerId);
            return false;
        }
    }

    public static void notifySenderAboutPlanetLeave(UUID senderId, String planetOwnerName) {
        final MLPSounds sounds = INSTANCE.getSounds();
        final Player sender = Bukkit.getPlayer(senderId);

        if (sender != null) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_LEAVE_SUCCESS.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            sounds.get("planet-leave-success").play(sender);
        }
    }

    public static void notifyMembersAboutPlanetLeave(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String planetOwnerName
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String callerName = playerManager.getPlayerNameById(callerId);

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_LEAVE_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", callerName),
                            Placeholder.parsed("planet_owner", planetOwnerName)
                    ));
                    sounds.get("planet-leave-notify-members").play(onlineMember);
                });
    }

    public static void handlePlayerLeavePlanet(PlanetData planetData, UUID playerId) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

        final String planetOwnerName = playerManager.getPlayerNameById(planetData.getPlanetId());

        // If the planet is not loaded on a remote server, remove the player from the planet data
        // and modify the data on this server
        // the instance of the data class in player and planet is the same one
        planetData.getMembers().remove(playerId);
        planetDataManager.saveValue(planetData);

        notifySenderAboutPlanetLeave(playerId, planetOwnerName);
        notifyMembersAboutPlanetLeave(
                planetData.getMembers(true),
                playerId,
                planetOwnerName
        );
    }

    public static void notifySenderAboutPlayerKick(Player sender, UUID planetId, UUID playerId) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final String targetName = playerManager.getPlayerNameById(playerId);

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_KICK_SUCCESS.getValue(),
                Placeholder.parsed("planet_owner", playerManager.getPlayerNameById(planetId)),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("planet-kick-success").play(sender);
    }

    public static void notifyMembersAboutPlayerKick(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_KICK_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("kicked_player", targetName)
                    ));
                    sounds.get("planet-kick-notify-members").play(onlineMember);
                });
    }

    public static void notifyKickedPlayerAboutKick(
            @NotNull UUID playerId,
            @NotNull UUID planetId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final Player kickedPlayer = Bukkit.getPlayer(playerId);
        if (kickedPlayer != null) {
            kickedPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_KICK_SUCCESS_MEMBER.getValue(),
                    Placeholder.parsed("planet_owner", playerManager.getPlayerNameById(planetId))
            ));
            sounds.get("planet-kick-success-member").play(kickedPlayer);
        }
    }

    public static void removePlayerFromPlayerData(
            @NotNull UUID playerId,
            @NotNull PlanetData planetData
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPPlayer player = playerManager.get(playerId);

        if (player != null) {
            player.getMemberPlanets().remove(planetData);
            playerManager.saveValue(player);
        }
    }

    public static void removePlayerFromPlanetData(
            @NotNull UUID playerId,
            @NotNull PlanetData planetData
    ) {
        planetData.getMembers().remove(playerId);
        INSTANCE.getPlanetDataManager().saveValue(planetData);
    }
}
