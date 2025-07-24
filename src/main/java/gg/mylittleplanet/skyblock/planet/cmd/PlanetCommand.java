package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.commandapi.CommandAPICommand;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.database.type.LocationData;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetMemberArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetReceivedInviteArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetSentInviteArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetHome;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.*;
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
import org.jetbrains.annotations.Nullable;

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

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final PlanetData currentPlanetData = planetDataManager.get(playerId);
                                if (currentPlanetData != null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_ALREADY_EXISTS.getValue()));
                                    sounds.get("planet-already-exists").play(sender);
                                    return;
                                }

                                final PlanetData newPlanetData = new PlanetData(sender.getUniqueId(), template);

                                planetManager.createNewPlanetInstanceAsync(newPlanetData).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.getValue()));
                                        sounds.get("unexpected-error").play(sender);
                                        return;
                                    }

                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.getValue()));
                                    sounds.get("planet-creation-success").play(sender);

                                    planet.joinPlayer(sender);
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("home")
                        .withAliases("go")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    remotePlanetManager.joinRemotePlanet(sender, targetServer, planetId);
                                    return;
                                }

                                planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    planet.joinPlayer(sender);
                                });
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("sethome")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                                // different server has the planet loaded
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

                                    final Location planetHomeLoc = sender.getLocation().clone();
                                    planetHomeLoc.setX(NumberUtils.roundBy(planetHomeLoc.getX(), 1));
                                    planetHomeLoc.setY(NumberUtils.roundBy(planetHomeLoc.getY(), 1));
                                    planetHomeLoc.setZ(NumberUtils.roundBy(planetHomeLoc.getZ(), 1));

                                    final PlanetData planetData = planet.getPlanetData();

                                    final PlanetHome planetHome = new PlanetHome(
                                            LocationData.fromBukkitLocation(planetHomeLoc),
                                            planetData.getPlanetHome().publicHome()
                                    );
                                    planetData.setPlanetHome(planetHome);

                                    final String planetOwnerName = playerManager.getPlayerNameById(planetId);
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_HOME_SET.getValue(),
                                            Placeholder.parsed("planet_owner", planetOwnerName),
                                            Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                                            Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                                            Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
                                    ));
                                    sounds.get("planet-home-set").play(sender);

                                    notifyMembersAboutHomeSet(planetData.getMembers(true), playerId, planetHome);

                                    // Notify members on remote servers about the warp set
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
                                    remoteEventBus.post(new RemotePlanetPlayerSetHomeEvent(
                                            planetId,
                                            playerId,
                                            planetHome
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
                                final UUID planetId = playerManager.getPlayerIdByName(targetName);
                                if (planetId == null) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLAYER_PLANET_NOT_FOUND.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("player-planet-not-found").play(sender);
                                    return;
                                }

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                // If the planet is loaded on a remote server, warp to it
                                if (targetServer != null) {
                                    final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                    if (!remotePlanetData.isPublicHome()) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_WARP_NOT_PUBLIC.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-warp-not-public").play(sender);
                                        return;
                                    }

                                    remotePlanetManager.warpToRemotePlanet(sender, targetServer, planetId);
                                    notifyMembersAboutWarpUse(
                                            remotePlanetData.getMembers(true),
                                            sender.getUniqueId()
                                    );
                                    return;
                                }

                                // If the planet is not loaded on a remote server try to see if it's loaded on this server
                                // If the planet is not even here it will load it from the database on this server
                                planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                    if (planet == null) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_NOT_CREATED.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    final MLPPlayer player = playerManager.get(sender.getUniqueId());

                                    if (handlePlayerWarp(player, planet, targetName)) {
                                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                        remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                                                planetId,
                                                player.getPlayerId(),
                                                serverId
                                        ));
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

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                                final UUID senderId = sender.getUniqueId();

                                final UUID targetPlayerId = playerManager.getPlayerIdByName(targetName);

                                if (targetPlayerId.equals(planetId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_INVITE_OWNER.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-invite-owner").play(sender);
                                    return;
                                }

                                final PlanetInvite invite = new PlanetInvite(
                                        new ObjectId(),
                                        System.currentTimeMillis(),
                                        System.currentTimeMillis() + (PlanetGlobalConfig.PlanetInvite.EXPIRE_TIME.getValue() * 1000),
                                        planetId,
                                        playerId,
                                        targetPlayerId
                                );

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                    if (remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_INVITE_ALREADY_INVITED.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-invite-already-invited").play(sender);
                                        return;
                                    }

                                    if (remotePlanetData.getMembers().contains(targetPlayerId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_INVITE_ALREADY_MEMBER.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-invite-already-member").play(sender);
                                        return;
                                    }

                                    remotePlanetManager.inviteRemotePlanetPlayer(sender, targetServer, playerId, invite);

                                    notifyEveryoneAboutInviteSent(
                                            senderId,
                                            targetPlayerId,
                                            planetId,
                                            remotePlanetData.getMembers(true)
                                    );

                                    return;
                                }

                                final PlanetData planetData = planetDataManager.get(planetId);
                                if (planetData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                if (planetData.getMembers().contains(targetPlayerId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_INVITE_ALREADY_MEMBER.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-invite-already-member").play(sender);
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

                                handleInviteSend(planetData, invite);

                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerInviteSentEvent(
                                        planetId,
                                        playerId,
                                        invite,
                                        serverId
                                ));
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("deinvite")
                        .withArguments(new PlanetSentInviteArgument())
                        .executesPlayer((sender, args) -> {
                            final PlanetInvite invite = args.getUnchecked(0);
                            assert invite != null;

                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                final UUID planetId = planetManager.getPlanetIdForPlayer(player);
                                final PlanetData planetData = planetDataManager.get(planetId);

                                if (planetData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.getValue()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                final UUID targetPlayerId = invite.getSenderId();

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    final String targetName = playerManager.getPlayerNameById(targetPlayerId);

                                    final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                    if (!remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-sent-invite-not-found").play(sender);
                                        return;
                                    }

                                    remotePlanetManager.deInviteRemotePlanetPlayer(sender, targetServer, planetId, invite);

                                    notifyEveryoneAboutDeInvite(
                                            playerId,
                                            targetPlayerId,
                                            planetData.getMembers(true)
                                    );

                                    return;
                                }

                                if (handleDeInvite(planetData, invite)) {
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                                            planetId,
                                            playerId,
                                            invite,
                                            serverId
                                    ));
                                }
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("join")
                        .withArguments(new PlanetReceivedInviteArgument())
                        .executesPlayer((sender, args) -> {
                            final PlanetInvite planetInvite = args.getUnchecked(0);
                            assert planetInvite != null;
                            final UUID planetId = planetInvite.getPlanetId();

                            final UUID playerId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(playerId);

                                // the planet data instance in the planet object will be modified on the remote server
                                player.getMemberPlanets().add(planetId);
                                playerManager.saveValue(player);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                    remotePlanetManager.acceptRemotePlanetInvite(planetInvite, targetServer);

                                    notifyEveryoneAboutInviteAccept(
                                            remotePlanetData.getMembers(true),
                                            playerId,
                                            planetId
                                    );
                                    return;
                                }

                                final PlanetData planetData = planetDataManager.get(planetId);
                                if (planetData == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLANET.getValue()));
                                    sounds.get("unknown-planet").play(sender);
                                    return;
                                }

                                if (handleInviteAccept(planetData, planetInvite)) {
                                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                    remoteEventBus.post(new RemotePlanetPlayerInviteAcceptEvent(
                                            planetId,
                                            playerId,
                                            serverId,
                                            planetInvite
                                    ));
                                } else {
                                    final String planetOwnerName = playerManager.getPlayerNameById(planetId);
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_RECEIVED_INVITE_NOT_FOUND.getValue(),
                                            Placeholder.parsed("planet_owner", planetOwnerName)
                                    ));
                                    sounds.get("planet-received-invite-not-found").play(sender);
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

                                final UUID planetId = player.getMemberPlanets().getFirst();

                                removePlanetFromPlayerData(
                                        player,
                                        planetId
                                );

                                final String planetOwnerName = playerManager.getPlayerNameById(planetId);
                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                // If the planet is loaded on a remote server make sure to modify the data there
                                if (targetServer != null) {
                                    final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                    remotePlanetManager.leaveRemovePlanet(sender, targetServer, planetId);
                                    notifyEveryoneAboutPlanetLeave(
                                            playerId,
                                            planetId,
                                            planetData.getMembers(true)
                                    );
                                    return;
                                }

                                final PlanetData planetData = planetDataManager.get(planetId);
                                handlePlayerLeavePlanet(planetData, playerId);

                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerLeaveEvent(
                                        planetId,
                                        playerId,
                                        serverId
                                ));

                                teleportPlayerAwayFromPlanet(sender.getUniqueId(), planetId);
                            }));
                        })
                )
                .withSubcommand(new CommandAPICommand("kick")
                        .withArguments(new PlanetMemberArgument(false))
                        .executesPlayer((sender, args) -> {
                            final UUID targetId = args.getUnchecked(0);
                            assert targetId != null;

                            final UUID senderId = sender.getUniqueId();

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer player = playerManager.get(senderId);
                                final UUID planetId = planetManager.getPlanetIdForPlayer(player);

                                if (planetId.equals(targetId)) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_KICK_OWNER.getValue()));
                                    sounds.get("planet-kick-owner").play(sender);
                                    return;
                                }

                                final String targetName = playerManager.getPlayerNameById(targetId);
                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                    if (!planetData.getMembers().contains(targetId)) {
                                        sender.sendMessage(ColorUtils.color(
                                                MLPMessages.PLANET_PLAYER_NOT_MEMBER.getValue(),
                                                Placeholder.parsed("player", targetName)
                                        ));
                                        sounds.get("planet-player-not-member").play(sender);
                                        return;
                                    }

                                    remotePlanetManager.kickRemotePlanetPlayer(senderId, targetServer, planetId, targetId);
                                    notifyEveryoneAboutPlayerKick(
                                            planetId,
                                            senderId,
                                            targetId,
                                            targetName,
                                            planetData.getMembers(true)
                                    );
                                    return;
                                }

                                final PlanetData planetData = planetDataManager.get(planetId);

                                if (!planetData.getMembers().contains(targetId)) {
                                    sender.sendMessage(ColorUtils.color(
                                            MLPMessages.PLANET_PLAYER_NOT_MEMBER.getValue(),
                                            Placeholder.parsed("player", targetName)
                                    ));
                                    sounds.get("planet-player-not-member").play(sender);
                                    return;
                                }

                                handlePlayerKick(
                                        planetId,
                                        targetId,
                                        senderId,
                                        planetData.getMembers(true)
                                );

                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerKickEvent(
                                        planetId,
                                        senderId,
                                        targetId,
                                        serverId
                                ));
                            }));
                        })
                );
    }

    public static void notifyMembersAboutHomeSet(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull PlanetHome planetHome
    ) {
        final Location planetHomeLoc = planetHome.location().toBukkitLocation();

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_HOME_SET_NOTIFY_MEMBERS.getValue(),
                            Placeholder.parsed("player", senderName),
                            Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                            Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                            Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
                    ));
                    sounds.get("planet-home-set-notify-members").play(onlineMember);
                });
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
        final PlanetData planetData = planet.getPlanetData();

        if (!planetData.getPlanetHome().publicHome()) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_NOT_PUBLIC.getValue(),
                    Placeholder.parsed("planet_owner", targetName)
            ));

            sounds.get("planet-warp-not-public").play(bukkitPlayer);
            return false;
        } else {
            planet.warpPlayer(bukkitPlayer);
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_USE.getValue(),
                    Placeholder.parsed("planet_owner", targetName)
            ));
            sounds.get("planet-warp-use").play(bukkitPlayer);

            notifyMembersAboutWarpUse(planetData.getMembers(true), player.getPlayerId());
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

    public static void handleRecipientInviteReceive(
            @NotNull UUID targetPlayerId,
            @NotNull UUID planetId
    ) {

        final Player targetBukkitPlayer = Bukkit.getPlayer(targetPlayerId);
        if (targetBukkitPlayer != null && targetBukkitPlayer.isOnline()) {
            final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
            final String planetOwnerName = playerManager.getPlayerNameById(planetId);
            final String targetName = playerManager.getPlayerNameById(targetPlayerId);

            final MLPSounds sounds = INSTANCE.getSounds();

            targetBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_RECEIVED.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName),
                    Placeholder.parsed("sender", targetName)
            ));
            sounds.get("planet-invite-received").play(targetBukkitPlayer);

            final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
            planetInvitesManager.loadInvitesForRecipient(targetPlayerId);
        }
    }

    public static void notifySenderAboutInviteSent(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId,
            @NotNull UUID planetId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String targetName = playerManager.getPlayerNameById(targetPlayerId);

        final String planetOwnerName = playerManager.getPlayerNameById(planetId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_SUCCESS.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName),
                    Placeholder.parsed("player", targetName)
            ));

            sounds.get("planet-invite-success").play(senderBukkitPlayer);
        }
    }

    public static void notifyEveryoneAboutInviteSent(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId,
            @NotNull UUID planetId,
            @NotNull Set<UUID> members
    ) {
        notifySenderAboutInviteSent(
                senderId,
                targetPlayerId,
                planetId
        );

        handleRecipientInviteReceive(
                targetPlayerId,
                planetId
        );

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String targetName = playerManager.getPlayerNameById(targetPlayerId);

        notifyMembersAboutInviteSent(
                members,
                senderId,
                targetName
        );
    }

    public static void handleInviteSend(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID senderId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        planetInvitesManager.addValue(planetId, invite);
        planetInvitesManager.saveAction();

        notifyEveryoneAboutInviteSent(
                senderId,
                targetPlayerId,
                planetId,
                planetData.getMembers(true)
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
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

    public static void notifyEveryoneAboutDeInvite(
            @NotNull UUID inviteSenderId,
            @NotNull UUID inviteRecipientId,
            @NotNull Set<UUID> members
    ) {
        notifySenderAboutInviteRemove(
                inviteSenderId,
                inviteRecipientId
        );

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);
        notifyMembersAboutInviteRemove(
                members,
                inviteSenderId,
                inviteRecipientName
        );
    }

    public static boolean handleDeInvite(PlanetData planetData, PlanetInvite invite) {
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = invite.getPlanetId();
        final UUID inviteRecipientId = invite.getRecipientId();

        final MLPSounds sounds = INSTANCE.getSounds();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

        final String inviteRecipientName = playerManager.getPlayerNameById(inviteRecipientId);

        if (!planetInvitesManager.removeValue(planetId, invite)) {
            final Player sender = Bukkit.getPlayer(inviteSenderId);
            if (sender != null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.getValue(),
                        Placeholder.parsed("player", inviteRecipientName)
                ));
                sounds.get("planet-sent-invite-not-found").play(sender);
            }
            return false;
        }

        planetInvitesManager.saveAction();

        notifyEveryoneAboutDeInvite(
                inviteSenderId,
                inviteRecipientId,
                planetData.getMembers(true)
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

        return true;
    }

    public static void notifyMembersAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID inviteAccepterId,
            @NotNull String planetOwnerName
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameById(inviteAccepterId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(inviteAccepterId))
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

    public static void notifyRecipientAboutInviteAccept(
            @NotNull UUID recipientID,
            @NotNull String planetOwnerName
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(recipientID);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_JOIN_SUCCESS.getValue(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            sounds.get("planet-join-success").play(senderBukkitPlayer);
        }
    }

    public static void notifyEveryoneAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID recipientId,
            @NotNull UUID planetId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String planetOwnerName = playerManager.getPlayerNameById(planetId);

        notifyRecipientAboutInviteAccept(recipientId, planetOwnerName);

        notifyMembersAboutInviteAccept(
                members,
                recipientId,
                planetOwnerName
        );
    }

    public static boolean handleInviteAccept(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        final UUID senderId = invite.getSenderId();
        final UUID planetId = planetData.getPlanetId();
        final UUID recipientId = invite.getRecipientId();

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

        if (planetInvitesManager.removeValue(planetId, invite)) {
            final String planetOwnerName = playerManager.getPlayerNameById(planetId);

            planetInvitesManager.saveAction();
            planetData.getMembers().add(invite.getRecipientId());
            planetDataManager.saveValue(planetData);

            notifyEveryoneAboutInviteAccept(
                    planetData.getMembers(true),
                    recipientId,
                    planetId
            );

            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

            return true;
        } else {
            INSTANCE.getLogger().severe("Failed to remove invite for planet: " + planetId + " for player: " + senderId);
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

    public static void notifyEveryoneAboutPlanetLeave(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            @NotNull Set<UUID> members
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String planetOwnerName = playerManager.getPlayerNameById(planetId);

        notifySenderAboutPlanetLeave(playerId, planetOwnerName);
        notifyMembersAboutPlanetLeave(
                members,
                playerId,
                planetOwnerName
        );
        teleportPlayerAwayFromPlanet(playerId, planetId);
    }

    public static void handlePlayerLeavePlanet(PlanetData planetData, UUID playerId) {
        removePlayerFromPlanetData(
                playerId,
                planetData
        );

        notifyEveryoneAboutPlanetLeave(
                playerId,
                planetData.getPlanetId(),
                planetData.getMembers(true)
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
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

    public static void removePlanetFromPlayerData(
            @NotNull MLPPlayer player,
            @NotNull UUID planetId
    ) {
        player.getMemberPlanets().remove(planetId);

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        playerManager.saveValue(player);
    }

    public static void removePlayerFromPlanetData(
            @NotNull UUID playerId,
            @NotNull PlanetData planetData
    ) {
        planetData.getMembers().remove(playerId);
        INSTANCE.getPlanetDataManager().saveValue(planetData);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }

    public static void notifyEveryoneAboutPlayerKick(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            @NotNull UUID targetId,
            @NotNull String targetName,
            @NotNull Set<UUID> members
    ) {
        final Player sender = Bukkit.getPlayer(playerId);
        if (sender != null)
            notifySenderAboutPlayerKick(sender, planetId, targetId);

        notifyKickedPlayerAboutKick(
                targetId,
                planetId
        );
        notifyMembersAboutPlayerKick(
                members,
                playerId,
                targetName
        );

        teleportPlayerAwayFromPlanet(targetId, planetId);
    }

    public static void handlePlayerKick(
            @NotNull UUID planetId,
            @NotNull UUID targetId,
            @NotNull UUID senderId,
            @NotNull Set<UUID> members
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        final @Nullable String playerServerId = playerManager.getServerByPlayerId(targetId);
        final boolean onlineOnRemoteServer = playerServerId != null && !playerServerId.equals(INSTANCE.getServerId());
        // if he's online elsewhere we want to remove data from the player instance there
        if (!onlineOnRemoteServer) {
            final MLPPlayer targetPlayer = playerManager.get(targetId);
            removePlanetFromPlayerData(targetPlayer, planetId);
        }

        final String targetName = playerManager.getPlayerNameById(targetId);
        notifyEveryoneAboutPlayerKick(
                planetId,
                senderId,
                targetId,
                targetName,
                members
        );
    }

    public static void teleportPlayerAwayFromPlanet(UUID targetId, UUID planetId) {
        final @Nullable Player player = Bukkit.getPlayer(targetId);
        if (player == null) return;

        if (player.getWorld().getName().equals(planetId.toString())) {
            final World spawnWorld = Bukkit.getWorld(WorldManagerConfig.SPAWN_WORLD_NAME.getValue());
            player.teleportAsync(spawnWorld.getSpawnLocation());
        }
    }
}
