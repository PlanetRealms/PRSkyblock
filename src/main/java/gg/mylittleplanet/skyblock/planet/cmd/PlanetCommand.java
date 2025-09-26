package gg.mylittleplanet.skyblock.planet.cmd;

import gg.mylittleplanet.commandapi.arguments.LiteralArgument;
import gg.mylittleplanet.commandapi.arguments.LongArgument;
import gg.mylittleplanet.commandapi.arguments.MultiLiteralArgument;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.skyblock.annotation.MLPCommand;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.leaderboard.gui.PlanetLeaderboardGUI;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.bank.gui.PlanetBankGUI;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinGUI;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetMemberArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetReceivedInviteArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetSentInviteArgument;
import gg.mylittleplanet.skyblock.planet.cmd.arg.PlanetTemplateArgument;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.history.PlanetHistoryGUI;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.gui.PlanetMembersGUI;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.points.gui.PlanetPointsGUI;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerKickEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerLeaveEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerSetHomeEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingsGUI;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.gui.PlanetSkillsGUI;
import gg.mylittleplanet.skyblock.planet.upgrade.gui.PlanetUpgradeGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cmd.arg.KnownPlayerNameArgument;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.skyblock.world.WorldManagerConfig;
import gg.mylittleplanet.toolkit.command.tree.UsageCommandTree;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Command for managing planets, including creating, joining, inviting, and leaving planets.
 * This command is registered with the CommandAPI and provides various subcommands for planet management.
 */
@MLPCommand
public class PlanetCommand extends UsageCommandTree {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final String serverId = INSTANCE.getServerId();
    private final PlayerActionCooldownManager cooldownManager = INSTANCE.getPlayerActionCooldownManager();

    public PlanetCommand() {
        super("planet");

        this.thenNestedWithUsage(
                        new LiteralArgument("create"),
                        new PlanetTemplateArgument()
                                .executesPlayer((sender, args) -> {
                                    final String template = args.getUnchecked(0);
                                    assert template != null;

                                    final UUID playerId = sender.getUniqueId();

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-create", 2500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        // technically might fetch it from the db, but it's needed to know if the player already has a planet
                                        final PlanetData currentPlanetData = planetDataManager.get(playerId, false);
                                        if (currentPlanetData != null) {
                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_ALREADY_EXISTS.get()));
                                            sounds.get("planet-already-exists").play(sender);
                                            return;
                                        }

                                        final PlanetData newPlanetData = new PlanetData(sender.getUniqueId(), template);

                                        // will create the world and the planet instance
                                        planetManager.createNewPlanetInstanceAsync(newPlanetData).thenAccept(planet -> {
                                            // something unexpected happened probably when creating the world
                                            if (planet == null) {
                                                ErrorLog.unexpectedError(sender, "Error while creating new planet instance");
                                                return;
                                            }

                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.get()));
                                            sounds.get("planet-creation-success").play(sender);

                                            planet.joinPlayer(sender, null);
                                        }).exceptionally(throwable -> {
                                            ErrorLog.unexpectedError(sender, "Error while creating new planet instance", throwable);
                                            return null;
                                        });
                                    }));
                                })
                )
                .then(new MultiLiteralArgument("home", "home", "go")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-home"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-home", 1000))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer != null) {
                                    remotePlanetManager.joinRemotePlanet(sender, targetServer, planetId, null);
                                    return;
                                }

                                // if the planet is not loaded on a remote server we get it from here if it's present
                                // or we just load it from the database here
                                planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                    if (planet == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-home", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    planet.joinPlayer(sender, null);
                                }).exceptionally(throwable -> {
                                    ErrorLog.unexpectedError(sender, "Error while joining planet home", throwable);
                                    return null;
                                });
                            }));
                        })
                )
                .then(new LiteralArgument("sethome")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-set-home"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-set-home", 1500))
                                return;

                            final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                            final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                            // if there is the planet loaded on a remote server the player needs to be
                            // there to be able to set the home
                            // he also needs to be in the planet's world
                            if (targetServer != null || !sender.getWorld().getName().equals(planetId.toString())) {
                                sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
                                sounds.get("not-on-planet").play(sender);
                                return;
                            }

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final PlanetData planetData = planetDataManager.get(planetId, true);

                                if (planetData == null) {
                                    cooldownManager.addActionCooldown(sender, "planet-not-created-set-home", 3000);
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                    sounds.get("planet-not-created").play(sender);
                                    return;
                                }

                                if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                        sender,
                                        planetData,
                                        PlanetMemberSettingImpl.PLANET_WARP_LOCATION_SET
                                )) return;

                                final Location planetHomeLoc = sender.getLocation().clone();
                                planetHomeLoc.setX(NumberUtils.roundBy(planetHomeLoc.getX(), 1));
                                planetHomeLoc.setY(NumberUtils.roundBy(planetHomeLoc.getY(), 1));
                                planetHomeLoc.setZ(NumberUtils.roundBy(planetHomeLoc.getZ(), 1));

                                final LocationData planetHome = LocationData.fromBukkitLocation(planetHomeLoc);
                                planetData.setPlanetHomeLocation(planetHome);

                                final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);
                                sender.sendMessage(ColorUtils.color(
                                        MLPMessages.PLANET_HOME_SET.get(),
                                        Placeholder.parsed("planet_owner", planetOwnerName),
                                        Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                                        Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                                        Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
                                ));
                                sounds.get("planet-home-set").play(sender);

                                notifyMembersAboutHomeSet(planetData.getMembersUUIDs(true), playerId, planetHome, true);

                                // Notify members on remote servers about the warp set
                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

                                // this will notify the remote servers about the home set so they can
                                // notify the planet members on that server about it
                                remoteEventBus.post(new RemotePlanetPlayerSetHomeEvent(
                                        planetId,
                                        playerId,
                                        planetHome
                                ));
                            }));
                        })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("warp"),
                        new KnownPlayerNameArgument("player", false)
                                .executesPlayer((sender, args) -> {
                                    final UUID senderId = sender.getUniqueId();

                                    final String targetName = args.getUnchecked(0);
                                    assert targetName != null;

                                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-warp"))
                                        return;

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-warp", 1500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID targetPlayerId = playerManager.getPlayerIdByName(targetName);
                                        // player doesn't have a planet created yet
                                        if (targetPlayerId == null) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                                                    Placeholder.parsed("player", targetName)
                                            ));
                                            sounds.get("player-planet-not-found").play(sender);
                                            return;
                                        }
                                        final UUID planetId = playerManager.getPlanetIdForPlayer(targetPlayerId);

                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                        // If the planet is loaded on a remote server, warp to it there
                                        if (targetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                            if (!Boolean.TRUE.equals(remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_HOME).getValue())) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                                                        Placeholder.parsed("player", targetName)
                                                ));
                                                sounds.get("planet-warp-not-public").play(sender);
                                                return;
                                            }

                                            remotePlanetManager.warpToRemotePlanet(sender, targetServer, planetId);
                                            notifyMembersAboutWarpUse(
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    sender.getUniqueId()
                                            );
                                            return;
                                        }

                                        // If the planet is not loaded on a remote server try to see if it's loaded on this server
                                        // If the planet is not even here it will load it from the database on this server
                                        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planet -> {
                                            if (planet == null) {
                                                cooldownManager.addActionCooldown(sender, "planet-not-created-warp", 3000);
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                                                        Placeholder.parsed("player", targetName)
                                                ));
                                                sounds.get("player-planet-not-found").play(sender);
                                                return;
                                            }

                                            if (handlePlayerWarp(sender, planet, targetName)) {
                                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                                remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                                                        planetId,
                                                        senderId,
                                                        serverId
                                                ));
                                            }
                                        }).exceptionally(throwable -> {
                                            ErrorLog.unexpectedError(sender, "Error while warping to planet", throwable);
                                            return null;
                                        });
                                    }));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("invite"),
                        new KnownPlayerNameArgument("player", true)
                                .executesPlayer((sender, args) -> {
                                    final String targetName = args.getUnchecked(0);
                                    assert targetName != null;

                                    final UUID playerId = sender.getUniqueId();

                                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-invite"))
                                        return;

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-invite", 1500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                        final UUID targetPlayerId = playerManager.getPlayerIdByName(targetName);

                                        // don't allow inviting owner of the planet
                                        if (targetPlayerId.equals(planetId)) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_INVITE_OWNER.get(),
                                                    Placeholder.parsed("player", targetName)
                                            ));
                                            sounds.get("planet-invite-owner").play(sender);
                                            return;
                                        }

                                        final PlanetInvite invite = new PlanetInvite(
                                                new ObjectId(),
                                                System.currentTimeMillis(),
                                                System.currentTimeMillis() + (PlanetGlobalConfig.PlanetInvite.EXPIRE_TIME.get() * 1000),
                                                planetId,
                                                playerId,
                                                targetPlayerId
                                        );

                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                        if (targetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                            // player already invited to the planet
                                            if (remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_INVITE_ALREADY_INVITED.get(),
                                                        Placeholder.parsed("player", targetName)
                                                ));
                                                sounds.get("planet-invite-already-invited").play(sender);
                                                return;
                                            }

                                            final RemotePlanetMember remoteTargetMember = remotePlanetData.getMembers().get(targetPlayerId);

                                            // player already member of the planet
                                            if (remoteTargetMember != null) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_INVITE_ALREADY_MEMBER.get(),
                                                        Placeholder.parsed("player", targetName)
                                                ));
                                                sounds.get("planet-invite-already-member").play(sender);
                                                return;
                                            }

                                            // if player is a member and not owner do a permission check
                                            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                    sender,
                                                    remotePlanetData,
                                                    PlanetMemberSettingImpl.INVITE_MEMBERS
                                            )) return;

                                            remotePlanetManager.inviteRemotePlanetPlayer(sender, targetServer, playerId, invite);

                                            notifyEveryoneAboutInviteSent(
                                                    invite,
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    true
                                            );

                                            // warn the sender about member limit reached
                                            if (remotePlanetData.getMembers().size() >= remotePlanetData.getMemberLimit()) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_INVITE_MEMBER_LIMIT.get()
                                                ));
                                                sounds.get("planet-invite-member-limit").play(sender);
                                            }

                                            return;
                                        }

                                        final PlanetData planetData = planetDataManager.get(planetId, true);
                                        if (planetData == null) {
                                            cooldownManager.addActionCooldown(sender, "planet-not-created-invite", 3000);
                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                            sounds.get("planet-not-created").play(sender);
                                            return;
                                        }

                                        // player already invited to the planet
                                        if (planetData.getMembersUUIDs(false).contains(targetPlayerId)) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_INVITE_ALREADY_MEMBER.get(),
                                                    Placeholder.parsed("player", targetName)
                                            ));
                                            sounds.get("planet-invite-already-member").play(sender);
                                            return;
                                        }


                                        final List<PlanetInvite> planetInvites = planetInvitesManager.get(planetId);

                                        // player already invited to the planet
                                        if (planetInvites != null && planetInvites.stream()
                                                .anyMatch(planetInvite -> planetInvite.getRecipientId().equals(targetPlayerId))
                                        ) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_INVITE_ALREADY_INVITED.get(),
                                                    Placeholder.parsed("player", targetName)
                                            ));
                                            sounds.get("planet-invite-already-invited").play(sender);
                                            return;
                                        }

                                        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                sender,
                                                planetData,
                                                PlanetMemberSettingImpl.INVITE_MEMBERS
                                        )) return;

                                        handleInviteSend(planetData, invite);

                                        // warn the sender about member limit reached
                                        if (planetData.getMembers().size() >= planetData.getMemberLimit()) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_INVITE_MEMBER_LIMIT.get()
                                            ));
                                            sounds.get("planet-invite-member-limit").play(sender);
                                        }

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
                .thenNestedWithUsage(
                        new LiteralArgument("deinvite"),
                        new PlanetSentInviteArgument()
                                .executesPlayer((sender, args) -> {
                                    final PlanetInvite invite = args.getUnchecked(0);
                                    assert invite != null;

                                    final UUID playerId = sender.getUniqueId();

                                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-deinvite"))
                                        return;

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-deinvite", 1500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                        final UUID targetPlayerId = invite.getSenderId();

                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                        // If the planet is loaded on a remote server, de-invite the player there
                                        if (targetServer != null) {
                                            final String targetName = playerManager.getPlayerNameByIdSafe(targetPlayerId);

                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                            // player is not invited to the planet
                                            if (!remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                                                        Placeholder.parsed("player", targetName)
                                                ));
                                                sounds.get("planet-sent-invite-not-found").play(sender);
                                                return;
                                            }

                                            remotePlanetManager.deInviteRemotePlanetPlayer(sender, targetServer, planetId, invite);

                                            notifyEveryoneAboutDeInvite(
                                                    playerId,
                                                    targetPlayerId,
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    true
                                            );

                                            return;
                                        }

                                        final PlanetData planetData = planetDataManager.get(planetId, true);

                                        if (planetData == null) {
                                            cooldownManager.addActionCooldown(sender, "planet-not-created-deinvite", 3000);
                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                            sounds.get("planet-not-created").play(sender);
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
                .thenNestedWithUsage(
                        new LiteralArgument("join"),
                        new PlanetReceivedInviteArgument()
                                .executesPlayer((sender, args) -> {
                                    final PlanetInvite planetInvite = args.getUnchecked(0);
                                    assert planetInvite != null;
                                    final UUID planetId = planetInvite.getPlanetId();

                                    final UUID playerId = sender.getUniqueId();

                                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created-join"))
                                        return;

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-join", 1500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        // the player is definitely on this server. It's safe to call this since it should
                                        // already be cached anyway
                                        final MLPPlayer player = playerManager.getFromCache(playerId);

                                        final String playerPlanetServer = remotePlanetManager.getServerByPlanetId(playerId);
                                        // If the planet is loaded on a remote server
                                        if (playerPlanetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(playerPlanetServer, playerId);

                                            if (!remotePlanetData.getMembers().isEmpty()) {
                                                notifySenderAboutNeedingToKickPlanetMembers(sender);
                                                return;
                                            }
                                        } else {
                                            final PlanetData planetData = planetDataManager.get(playerId, true);

                                            if (planetData != null && !planetData.getMembers().isEmpty()) {
                                                notifySenderAboutNeedingToKickPlanetMembers(sender);
                                                return;
                                            }
                                        }

                                        // we can modify only the player data here
                                        // for the planet data we need to make sure it's not loaded on a remote server first
                                        // and either handle it there or handle it here where it is either loaded or will be loaded from the database
                                        player.setMemberPlanet(planetId);
                                        playerManager.saveValue(player);

                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                        // If the planet is loaded on a remote server, accept the invite there
                                        if (targetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                            if (remotePlanetData.getMemberLimit() <= remotePlanetData.getMembers().size()) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_MEMBER_LIMIT_REACHED.get(),
                                                        Placeholder.parsed("limit", String.valueOf(remotePlanetData.getMemberLimit()))
                                                ));
                                                sounds.get("planet-member-limit-reached").play(sender);
                                                return;
                                            }

                                            remotePlanetManager.acceptRemotePlanetInvite(planetInvite, targetServer);
                                            planetInvitesManager.removeFromCache(planetId, planetInvite);

                                            notifyEveryoneAboutInviteAccept(
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    playerId,
                                                    planetId,
                                                    true
                                            );
                                            return;
                                        }

                                        final PlanetData planetData = planetDataManager.get(planetId, true);
                                        if (planetData == null) {
                                            cooldownManager.addActionCooldown(sender, "planet-not-created-join", 3000);
                                            sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLANET.get()));
                                            sounds.get("unknown-planet").play(sender);
                                            return;
                                        }

                                        if (planetData.getMemberLimit() <= planetData.getMembers().size()) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_MEMBER_LIMIT_REACHED.get(),
                                                    Placeholder.parsed("limit", String.valueOf(planetData.getMemberLimit()))
                                            ));
                                            sounds.get("planet-member-limit-reached").play(sender);
                                            return;
                                        }

                                        // player is not invited to the planet
                                        if (!handleInviteAccept(planetData, planetInvite)) {
                                            final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_RECEIVED_INVITE_NOT_FOUND.get(),
                                                    Placeholder.parsed("planet_owner", planetOwnerName)
                                            ));
                                            sounds.get("planet-received-invite-not-found").play(sender);
                                            return;
                                        }

                                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                        remoteEventBus.post(new RemotePlanetPlayerInviteAcceptEvent(
                                                planetId,
                                                playerId,
                                                serverId,
                                                planetInvite
                                        ));
                                    }));
                                })
                )
                .then(new LiteralArgument("leave")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-leave", 1500))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                // the player is definitely on this server. It's safe to call this since it should
                                // already be cached anyway
                                final MLPPlayer player = playerManager.getFromCache(playerId);

                                if (player.getMemberPlanet() == null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_LEAVE_OWNER.get()));
                                    sounds.get("planet-leave-owner").play(sender);
                                    return;
                                }

                                final UUID planetId = player.getMemberPlanet();

                                // we can modify only the player data here
                                // for the planet data we need to make sure it's not loaded on a remote server first
                                // and either handle it there or handle it here where it is either loaded or will be loaded from the database
                                removePlanetFromPlayerData(
                                        player,
                                        planetId
                                );

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                // If the planet is loaded on a remote server make sure to modify the data there
                                if (targetServer != null) {
                                    final RemotePlanetData planetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                    remotePlanetManager.leaveRemovePlanet(sender, targetServer, planetId);
                                    notifyEveryoneAboutPlanetLeave(
                                            playerId,
                                            planetId,
                                            planetData.getMembersUUIDs(true),
                                            true
                                    );
                                    return;
                                }

                                final PlanetData planetData = planetDataManager.get(planetId, true);
                                handlePlayerLeavePlanet(planetData, playerId);

                                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                                remoteEventBus.post(new RemotePlanetPlayerLeaveEvent(
                                        planetId,
                                        playerId,
                                        serverId
                                ));
                            }));
                        })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("kick"),
                        new PlanetMemberArgument(false)
                                .executesPlayer((sender, args) -> {
                                    final UUID targetId = args.getUnchecked(0);
                                    if (targetId == null) return; // this happens when action is on cooldown

                                    final UUID senderId = sender.getUniqueId();

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-kick", 1500))
                                        return;

                                    if (cooldownManager.handleActionCooldown(sender, "planet-not-created"))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID planetId = playerManager.getPlanetIdForPlayer(senderId);

                                        // owner of the planet cannot be kicked
                                        if (planetId.equals(targetId)) {
                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_KICK_OWNER.get()));
                                            sounds.get("planet-kick-owner").play(sender);
                                            return;
                                        }

                                        final String targetName = playerManager.getPlayerNameByIdSafe(targetId);
                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                        // If the planet is loaded on a remote server, kick the player there
                                        if (targetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                            final RemotePlanetMember remoteMember = remotePlanetData.getMembers().get(targetId);

                                            // player is not a member of the planet
                                            if (remoteMember == null) {
                                                sender.sendMessage(ColorUtils.color(
                                                        MLPMessages.PLANET_PLAYER_NOT_MEMBER.get(),
                                                        Placeholder.parsed("player", targetName)
                                                ));
                                                sounds.get("planet-player-not-member").play(sender);
                                                return;
                                            }

                                            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                    sender,
                                                    remotePlanetData,
                                                    PlanetMemberSettingImpl.KICK_MEMBERS
                                            )) return;

                                            remotePlanetManager.kickRemotePlanetPlayer(senderId, targetServer, planetId, targetId);
                                            notifyEveryoneAboutPlayerKick(
                                                    planetId,
                                                    senderId,
                                                    targetId,
                                                    targetName,
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    true
                                            );
                                            return;
                                        }

                                        final PlanetData planetData = planetDataManager.get(planetId, true);
                                        // the argument handles the case where the planet is not created
                                        assert planetData != null;

                                        final PlanetMember targetMember = planetData.getMembers().get(targetId);

                                        // player is not a member of the planet
                                        if (targetMember == null) {
                                            sender.sendMessage(ColorUtils.color(
                                                    MLPMessages.PLANET_PLAYER_NOT_MEMBER.get(),
                                                    Placeholder.parsed("player", targetName)
                                            ));
                                            sounds.get("planet-player-not-member").play(sender);
                                            return;
                                        }

                                        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                sender,
                                                planetData,
                                                PlanetMemberSettingImpl.KICK_MEMBERS
                                        )) return;

                                        removePlayerFromPlanetData(
                                                targetId,
                                                planetData
                                        );

                                        handlePlayerKick(
                                                planetId,
                                                targetId,
                                                senderId,
                                                planetData.getMembersUUIDs(true)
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
                )
                .then(new MultiLiteralArgument("bin", "bin", "collect")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-bin-gui-open", 1500))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);
                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                if (targetServer != null) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
                                    sounds.get("not-on-planet").play(sender);
                                    return;
                                }

                                final PlanetInstance planet = planetManager.get(planetId);
                                // planet is not created or loaded or the player is not on the planet world
                                if (planet == null || !sender.getWorld().equals(planet.getWorldInstance().getBukkitWorld())) {
                                    sender.sendMessage(ColorUtils.color(MLPMessages.NOT_ON_PLANET.get()));
                                    sounds.get("not-on-planet").play(sender);
                                    return;
                                }

                                final PlanetData planetData = planet.getPlanetData();

                                // pre-load it here so that the calculations are done async
                                // this is because the gui initialization uses synchronized
                                // so it can technically block the thread
                                final PlanetBinGUI gui = new PlanetBinGUI(planetData);
                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                    gui.show(sender);
                                    sounds.get("planet-bin-gui-open").play(sender);
                                }));
                            }));
                        })
                )
                .then(new LiteralArgument("settings")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-settings"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-settings-gui-open", 1500))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer == null) {
                                    final PlanetData planetData = planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-settings", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }
                                }

                                final PlanetSettingsGUI gui = new PlanetSettingsGUI(planetId);
                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                        gui.show(sender)
                                ));
                            }));
                        })
                )
                .then(new LiteralArgument("members")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-members"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-members-gui-open", 1500))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer == null) {
                                    final PlanetData planetData = planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-members", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }
                                }

                                final PlanetMembersGUI gui = new PlanetMembersGUI(planetId);
                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                        gui.show(sender)
                                ));
                            }));
                        })
                )
                .then(new LiteralArgument("bank")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-bank"))
                                return;
                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-bank-gui-open", 1500))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                RemotePlanetData remotePlanetData;
                                if (targetServer != null) {
                                    remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                } else {
                                    final PlanetData planetData = planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-bank", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    remotePlanetData = RemotePlanetData.of(planetData);
                                }

                                if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                        sender,
                                        remotePlanetData,
                                        PlanetMemberSettingImpl.ACCESS_PLANET_BANK
                                )) return;

                                final PlanetBankGUI gui = new PlanetBankGUI(remotePlanetData);
                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                    gui.show(sender);
                                    sounds.get("planet-bank-gui-open").play(sender);
                                }));
                            }));
                        })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bank"),
                        new LiteralArgument("withdraw"),
                        new LongArgument("amount", 1)
                                .executesPlayer((sender, args) -> {
                                    final UUID playerId = sender.getUniqueId();
                                    final long amount = args.getUnchecked(0);

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-bank-withdraw", 1500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                        if (targetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                            final long planetBankBalance = remotePlanetData.getBankBalance();

                                            if (planetBankBalance < amount) {
                                                notEnoughFundsToWithdrawFromBank(sender, amount);
                                                return;
                                            }

                                            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                    sender,
                                                    remotePlanetData,
                                                    PlanetMemberSettingImpl.ACCESS_PLANET_BANK
                                            )) return;

                                            remotePlanetManager.withdrawRemotePlanetBank(
                                                    sender,
                                                    targetServer,
                                                    planetId,
                                                    amount
                                            );

                                            final EconomyContext context = new EconomyContext(EconomyAction.BANK_WITHDRAW);
                                            MLPEconomyType.MONEY.deposit(
                                                    playerId,
                                                    context,
                                                    amount
                                            );

                                            notifyMembersAboutPlanetBankWithdraw(
                                                    planetId,
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    playerId,
                                                    amount,
                                                    planetBankBalance - amount
                                            );

                                            notifySenderAboutPlanetBankWithdraw(
                                                    sender,
                                                    planetBankBalance - amount,
                                                    amount
                                            );

                                            return;
                                        }

                                        final PlanetData planetData = planetDataManager.get(planetId, true);

                                        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                sender,
                                                planetData,
                                                PlanetMemberSettingImpl.ACCESS_PLANET_BANK
                                        )) return;

                                        handlePlayerPlanetBankWithdraw(
                                                sender,
                                                planetData,
                                                amount
                                        );
                                    }));
                                })
                )
                .thenNestedWithUsage(
                        new LiteralArgument("bank"),
                        new LiteralArgument("deposit"),
                        new LongArgument("amount", 1)
                                .executesPlayer((sender, args) -> {
                                    final UUID playerId = sender.getUniqueId();
                                    final long amount = args.getUnchecked(0);

                                    if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-bank-deposit", 1500))
                                        return;

                                    taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                        final long playerBalance = MLPEconomyType.MONEY.getBalance(playerId);

                                        if (playerBalance < amount) {
                                            notEnoughFundsToDepositToBank(sender, playerBalance);
                                            return;
                                        }

                                        final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                        if (targetServer != null) {
                                            final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);

                                            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                    sender,
                                                    remotePlanetData,
                                                    PlanetMemberSettingImpl.ACCESS_PLANET_BANK
                                            )) return;

                                            final long newBankBalance = remotePlanetData.getBankBalance() + amount;
                                            if (handleBankLimitExceeded(sender, remotePlanetData.getBankLimit(), newBankBalance))
                                                return;

                                            remotePlanetManager.depositRemotePlanetBank(
                                                    sender,
                                                    targetServer,
                                                    planetId,
                                                    amount
                                            );

                                            final EconomyContext context = new EconomyContext(EconomyAction.BANK_DEPOSIT);
                                            MLPEconomyType.MONEY.withdraw(playerId, context, amount);

                                            notifyMembersAboutPlanetBankDeposit(
                                                    planetId,
                                                    remotePlanetData.getMembersUUIDs(true),
                                                    playerId,
                                                    amount,
                                                    newBankBalance
                                            );

                                            notifySenderAboutPlanetBankDeposit(
                                                    sender,
                                                    remotePlanetData.getBankBalance() + amount,
                                                    amount
                                            );
                                            return;
                                        }

                                        final PlanetData planetData = planetDataManager.get(planetId, true);
                                        if (planetData == null) {
                                            cooldownManager.addActionCooldown(sender, "planet-not-created-bank", 3000);
                                            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                            sounds.get("planet-not-created").play(sender);
                                            return;
                                        }

                                        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                                                sender,
                                                planetData,
                                                PlanetMemberSettingImpl.ACCESS_PLANET_BANK
                                        )) return;

                                        final long newBankBalance = planetData.getBankBalance() + amount;
                                        if (handleBankLimitExceeded(sender, planetData.getBankLimit(), newBankBalance))
                                            return;

                                        handlePlayerPlanetBankDeposit(
                                                sender,
                                                planetData,
                                                amount,
                                                playerBalance
                                        );
                                    }));
                                })
                )
                .then(new LiteralArgument("upgrade")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-upgrade"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-upgrade-gui-open", 1500))
                                return;

                            taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                // the player is definitely on this server. It's safe to call this since it should
                                // already be cached anyway
                                final MLPPlayer player = playerManager.getFromCache(playerId);

                                final UUID planetId = playerManager.getPlanetIdForPlayer(playerId);

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                                RemotePlanetData remotePlanetData;
                                if (targetServer != null) {
                                    remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                } else {
                                    final PlanetData planetData = planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-upgrade", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    remotePlanetData = RemotePlanetData.of(planetData);
                                }

                                final PlanetUpgradeGUI gui = new PlanetUpgradeGUI(player, remotePlanetData);
                                taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                    gui.show(sender);
                                    sounds.get("planet-upgrade-gui-open").play(sender);
                                }));
                            }));
                        })
                )
                .then(new LiteralArgument("skills")
                        .executesPlayer((sender, args) -> {
                            final UUID playerId = sender.getUniqueId();

                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-skills"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-skill-gui-open", 1500))
                                return;

                            this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
                                final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

                                RemotePlanetData remotePlanetData;
                                if (targetServer != null) {
                                    remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                } else {
                                    final PlanetData planetData = this.planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-skills", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    remotePlanetData = RemotePlanetData.of(planetData);
                                }

                                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                        new PlanetSkillsGUI(remotePlanetData).show(sender)
                                ));
                            }));
                        })
                )
                .then(new LiteralArgument("top")
                        .executesPlayer((sender, args) -> {
                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-top-gui-open", 1500))
                                return;

                            this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = this.playerManager.getPlanetIdForPlayer(sender.getUniqueId());
                                final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

                                RemotePlanetData remotePlanetData;
                                if (targetServer != null) {
                                    remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                } else {
                                    final PlanetData planetData = this.planetDataManager.get(planetId, true);
                                    if (planetData != null) {
                                        remotePlanetData = RemotePlanetData.of(planetData);
                                    } else {
                                        remotePlanetData = null;
                                    }
                                }

                                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                        new PlanetLeaderboardGUI(remotePlanetData, 0).show(sender)
                                ));
                            }));
                        })
                )
                .then(new LiteralArgument("history")
                        .executesPlayer((sender, args) -> {
                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-history-gui-open", 1500))
                                return;

                            this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = this.playerManager.getPlanetIdForPlayer(sender.getUniqueId());
                                final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

                                RemotePlanetData remotePlanetData;
                                if (targetServer != null) {
                                    remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
                                } else {
                                    final PlanetData planetData = this.planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }

                                    remotePlanetData = RemotePlanetData.of(planetData);
                                }

                                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                        new PlanetHistoryGUI(remotePlanetData).show(sender)
                                ));
                            }));
                        })
                )
                .then(new LiteralArgument("points")
                        .executesPlayer((sender, args) -> {
                            if (cooldownManager.handleActionCooldown(sender, "planet-not-created-points"))
                                return;

                            if (!cooldownManager.addAndHandleActionCooldown(sender, "planet-points-gui-open", 1500))
                                return;

                            this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
                                final UUID planetId = playerManager.getPlanetIdForPlayer(sender.getUniqueId());

                                final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                                if (targetServer == null) {
                                    final PlanetData planetData = planetDataManager.get(planetId, true);
                                    if (planetData == null) {
                                        cooldownManager.addActionCooldown(sender, "planet-not-created-points", 3000);
                                        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
                                        sounds.get("planet-not-created").play(sender);
                                        return;
                                    }
                                }

                                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 ->
                                        new PlanetPointsGUI(planetId).show(sender)
                                ));
                            }));
                        })
                );
    }

    public static void notifyMembersAboutHomeSet(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull LocationData planetHome,
            boolean deferredMessages
    ) {
        final Location planetHomeLoc = planetHome.toBukkitLocation();

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_HOME_SET_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("x", String.valueOf(planetHomeLoc.getX())),
                Placeholder.parsed("y", String.valueOf(planetHomeLoc.getY())),
                Placeholder.parsed("z", String.valueOf(planetHomeLoc.getZ()))
        );
        final String sound = "planet-home-set-notify-members";

        notifyMembers(members, callerId, msg, sound);

        if (deferredMessages)
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_home_set",
                    Map.of()
            );
    }


    public static void notifyMembersAboutWarpUse(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameByIdSafe(callerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_USE_NOTIFY_MEMBERS.get(),
                            Placeholder.parsed("player", senderName)
                    ));
                    sounds.get("planet-warp-use-notify-members").play(onlineMember);
                });
    }

    public static boolean handlePlayerWarp(
            @NotNull Player bukkitPlayer,
            @NotNull PlanetInstance planet,
            @NotNull String targetName
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();
        final PlanetData planetData = planet.getPlanetData();

        // planet home is not public
        if (!Boolean.TRUE.equals(planetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_HOME).getValue())) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                    Placeholder.parsed("planet_owner", targetName)
            ));

            sounds.get("planet-warp-not-public").play(bukkitPlayer);
            return false;
        }

        planet.warpPlayer(bukkitPlayer);
        bukkitPlayer.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_WARP_USE.get(),
                Placeholder.parsed("planet_owner", targetName)
        ));
        sounds.get("planet-warp-use").play(bukkitPlayer);

        notifyMembersAboutWarpUse(planetData.getMembersUUIDs(true), bukkitPlayer.getUniqueId());
        return true;
    }

    public static void notifyMembersAboutInviteSent(
            @NotNull PlanetInvite invite,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID callerId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameByIdSafe(callerId);
        final String targetName = playerManager.getPlayerNameByIdSafe(targetPlayerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_INVITE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("invited_player", targetName)
        );
        final String sound = "planet-invite-notify-members";

        notifyMembers(members, callerId, msg, sound);

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_invite",
                    Map.of(
                            "planetId", planetId.toString()
                    )
            );
        }
    }

    public static void handleRecipientInviteReceive(
            @NotNull PlanetInvite invite,
            boolean deferredMessages
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID targetPlayerId = invite.getRecipientId();

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);
        final String targetName = playerManager.getPlayerNameByIdSafe(targetPlayerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_INVITE_RECEIVED.get(),
                Placeholder.parsed("planet_owner", planetOwnerName),
                Placeholder.parsed("sender", targetName)
        );
        final String sound = "planet-invite-received";

        final Player targetBukkitPlayer = Bukkit.getPlayer(targetPlayerId);
        if (targetBukkitPlayer != null && targetBukkitPlayer.isOnline()) {
            final MLPSounds sounds = INSTANCE.getSounds();

            targetBukkitPlayer.sendMessage(msg);
            sounds.get(sound).play(targetBukkitPlayer);

            final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
            /*
             we need to load the invites again for the player because he can be on
             a remote server where the invites might not be loaded. Also we have just added
             a new invite to the DB so we just need to make sure the player has the latest invites
             in the memory cache
            */
            planetInvitesManager.loadInvitesForRecipient(targetPlayerId);
            return;
        }

        if (deferredMessages)
            addDeferredMessageToOfflineMembers(
                    Set.of(targetPlayerId),
                    msg,
                    sound,
                    invite.getExpiryTimestamp(),
                    "planet_invite",
                    Map.of(
                            "planetId", planetId.toString()
                    )
            );
    }

    public static void notifySenderAboutInviteSent(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId,
            @NotNull UUID planetId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String targetName = playerManager.getPlayerNameByIdSafe(targetPlayerId);

        final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_SUCCESS.get(),
                    Placeholder.parsed("planet_owner", planetOwnerName),
                    Placeholder.parsed("player", targetName)
            ));

            sounds.get("planet-invite-success").play(senderBukkitPlayer);
        }
    }

    public static void notifyEveryoneAboutInviteSent(
            @NotNull PlanetInvite invite,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID senderId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        notifySenderAboutInviteSent(
                senderId,
                targetPlayerId,
                planetId
        );

        handleRecipientInviteReceive(
                invite,
                deferredMessages
        );

        notifyMembersAboutInviteSent(
                invite,
                members,
                deferredMessages
        );
    }

    public static void handleInviteSend(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        final UUID planetId = invite.getPlanetId();

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        planetInvitesManager.addValue(planetId, invite);
        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        planetInvitesManager.saveAction();

        notifyEveryoneAboutInviteSent(
                invite,
                planetData.getMembersUUIDs(true),
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has technically not changed but the remote planet data holds the invites so we need to update it
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }

    public static void notifyMembers(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull Component msg,
            @Nullable String sound
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    if (sound != null) {
                        sounds.get(sound).play(onlineMember);
                    }
                });
    }

    public static void notifyMembersAboutInviteRemove(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_DEINVITE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("invited_player", targetName)
        );
        final String sound = "planet-deinvite-notify-members";

        notifyMembers(members, callerId, msg, sound);

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_deinvite",
                    Map.of(
                            "playerId", targetName
                    )
            );
        }
    }

    public static void notifySenderAboutInviteRemove(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String targetName = playerManager.getPlayerNameByIdSafe(targetPlayerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);

        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_DEINVITE_SUCCESS.get(),
                    Placeholder.parsed("player", targetName)
            ));

            sounds.get("planet-deinvite-success").play(senderBukkitPlayer);
        }
    }

    public static void notifyEveryoneAboutDeInvite(
            @NotNull UUID inviteSenderId,
            @NotNull UUID inviteRecipientId,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        notifySenderAboutInviteRemove(
                inviteSenderId,
                inviteRecipientId
        );

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String inviteRecipientName = playerManager.getPlayerNameByIdSafe(inviteRecipientId);
        notifyMembersAboutInviteRemove(
                members,
                inviteSenderId,
                inviteRecipientName,
                deferredMessages
        );
    }

    public static boolean handleDeInvite(PlanetData planetData, PlanetInvite invite) {
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = invite.getPlanetId();
        final UUID inviteRecipientId = invite.getRecipientId();

        final MLPSounds sounds = INSTANCE.getSounds();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();

        final String inviteRecipientName = playerManager.getPlayerNameByIdSafe(inviteRecipientId);

        // If the invite is not found, we cannot remove it
        if (!planetInvitesManager.removeValue(planetId, invite)) {
            final Player sender = Bukkit.getPlayer(inviteSenderId);
            if (sender != null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                        Placeholder.parsed("player", inviteRecipientName)
                ));
                sounds.get("planet-sent-invite-not-found").play(sender);
            }
            return false;
        }

        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        planetInvitesManager.saveAction();

        final PlayerDeferredMessagesManager deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();
        deferredMessagesManager.removePlanetInviteMessages(inviteRecipientId, planetId);

        notifyEveryoneAboutDeInvite(
                inviteSenderId,
                inviteRecipientId,
                planetData.getMembersUUIDs(true),
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has technically not changed but the remote planet data holds the invites so we need to update it
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

        return true;
    }

    public static void notifySenderAboutNeedingToKickPlanetMembers(@NotNull Player sender) {
        final MLPSounds sounds = INSTANCE.getSounds();
        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_JOIN_KICK_OWN_MEMBERS.get()));
        sounds.get("planet-join-kick-own-members").play(sender);
    }

    public static void notifyMembersAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID inviteAccepterId,
            @NotNull String planetOwnerName,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameByIdSafe(inviteAccepterId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_JOIN_SUCCESS_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("planet_owner", planetOwnerName)
        );
        final String sound = "planet-join-success-notify-members";

        notifyMembers(members, inviteAccepterId, msg, sound);

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_join",
                    Map.of()
            );
        }
    }

    public static void notifyRecipientAboutInviteAccept(
            @NotNull UUID recipientID,
            @NotNull String planetOwnerName
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();

        final Player senderBukkitPlayer = Bukkit.getPlayer(recipientID);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_JOIN_SUCCESS.get(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            sounds.get("planet-join-success").play(senderBukkitPlayer);
        }
    }

    public static void notifyEveryoneAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID recipientId,
            @NotNull UUID planetId,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);

        notifyRecipientAboutInviteAccept(recipientId, planetOwnerName);

        notifyMembersAboutInviteAccept(
                members,
                recipientId,
                planetOwnerName,
                deferredMessages
        );
    }

    public static boolean handleInviteAccept(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        final UUID planetId = planetData.getPlanetId();
        final UUID recipientId = invite.getRecipientId();

        final PlanetInvitesManager planetInvitesManager = INSTANCE.getPlanetInvitesManager();
        final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

        // If the invite is not found, we cannot accept it
        if (!planetInvitesManager.removeValue(planetId, invite)) {
            final Player recipientPlayer = Bukkit.getPlayer(recipientId);
            ErrorLog.unexpectedError(
                    recipientPlayer,
                    "Failed to remove invite for planet: " + planetId + " for player: " + recipientId
            );
            return false;
        }

        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        planetInvitesManager.saveAction();

        /*
         add the recipient to the planet members
         the player data part will be handled on the server where the player executed the command
         and thus where he's currently online
        */
        planetData.getMembers().put(invite.getRecipientId(), new PlanetMember());
        planetDataManager.saveValue(planetData);

        notifyEveryoneAboutInviteAccept(
                planetData.getMembersUUIDs(true),
                recipientId,
                planetId,
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has changed so we need to notify the remote servers about it so they can update their caches
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

        return true;
    }

    public static void notifySenderAboutPlanetLeave(UUID senderId, String planetOwnerName) {
        final MLPSounds sounds = INSTANCE.getSounds();
        final Player sender = Bukkit.getPlayer(senderId);

        if (sender != null) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_LEAVE_SUCCESS.get(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            sounds.get("planet-leave-success").play(sender);
        }
    }

    public static void notifyMembersAboutPlanetLeave(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String planetOwnerName,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String callerName = playerManager.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_LEAVE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", callerName),
                Placeholder.parsed("planet_owner", planetOwnerName)
        );
        final String sound = "planet-leave-notify-members";

        notifyMembers(members, callerId, msg, sound);

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_leave",
                    Map.of()
            );
        }
    }

    public static void notifyEveryoneAboutPlanetLeave(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String planetOwnerName = playerManager.getPlayerNameByIdSafe(planetId);

        notifySenderAboutPlanetLeave(playerId, planetOwnerName);
        notifyMembersAboutPlanetLeave(
                members,
                playerId,
                planetOwnerName,
                deferredMessages
        );
        teleportPlayerAwayFromPlanet(playerId, planetId);
    }

    public static void handlePlayerLeavePlanet(PlanetData planetData, UUID playerId) {
        // this method will be executed on the server where the planet is loaded
        // so we can safely modify the planet data here but the player data will be modified on the server
        // where the player is currently online, or it will be loaded from the database on the server where
        // the command was executed and modified there if the player is offline
        removePlayerFromPlanetData(
                playerId,
                planetData
        );

        notifyEveryoneAboutPlanetLeave(
                playerId,
                planetData.getPlanetId(),
                planetData.getMembersUUIDs(true),
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has changed so we need to notify the remote servers about it so they can update their caches
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }

    public static void notifySenderAboutPlayerKick(Player sender, UUID planetId, UUID playerId) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final String targetName = playerManager.getPlayerNameByIdSafe(playerId);

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_KICK_SUCCESS.get(),
                Placeholder.parsed("planet_owner", playerManager.getPlayerNameByIdSafe(planetId)),
                Placeholder.parsed("player", targetName)
        ));
        sounds.get("planet-kick-success").play(sender);
    }

    public static void notifyMembersAboutPlayerKick(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String senderName = playerManager.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_KICK_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("kicked_player", targetName)
        );
        final String sound = "planet-kick-notify-members";

        notifyMembers(members, callerId, msg, sound);

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_kick",
                    Map.of()
            );
        }
    }

    public static void notifyKickedPlayerAboutKick(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            boolean deferredMessages
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final MLPSounds sounds = INSTANCE.getSounds();

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_KICK_SUCCESS_MEMBER.get(),
                Placeholder.parsed("planet_owner", playerManager.getPlayerNameByIdSafe(planetId))
        );
        final String sound = "planet-kick-success-member";

        final Player kickedPlayer = Bukkit.getPlayer(playerId);
        if (kickedPlayer != null) {
            kickedPlayer.sendMessage(msg);
            sounds.get(sound).play(kickedPlayer);
        } else if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    Set.of(playerId),
                    msg,
                    sound,
                    -1,
                    "planet_kick",
                    Map.of()
            );
        }
    }

    public static void removePlanetFromPlayerData(
            @NotNull MLPPlayer player,
            @NotNull UUID planetId
    ) {
        player.removeMemberPlanet();
        // need to remove planet homes as well
        player.getHomes().clear();

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        playerManager.saveValue(player);
    }

    public static void removePlayerFromPlanetData(
            @NotNull UUID playerId,
            @NotNull PlanetData planetData
    ) {
        planetData.getMembers().keySet().removeIf(member -> member.equals(playerId));
        INSTANCE.getPlanetDataManager().saveValue(planetData);

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has changed, we need to notify other servers about it
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }

    public static void notifyEveryoneAboutPlayerKick(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            @NotNull UUID targetId,
            @NotNull String targetName,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final Player sender = Bukkit.getPlayer(playerId);
        if (sender != null)
            notifySenderAboutPlayerKick(sender, planetId, targetId);

        notifyKickedPlayerAboutKick(
                targetId,
                planetId,
                deferredMessages
        );
        notifyMembersAboutPlayerKick(
                members,
                playerId,
                targetName,
                deferredMessages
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
        // if the player is not online on some other server, we can safely remove the planet from his player data here
        // otherwise we need to make sure to remove the planet from his player data on the remote server because
        // that's where the player data is currently loaded
        if (!onlineOnRemoteServer) {
            final MLPPlayer targetPlayer = playerManager.get(targetId, false);
            removePlanetFromPlayerData(targetPlayer, planetId);
        }

        final String targetName = playerManager.getPlayerNameByIdSafe(targetId);
        notifyEveryoneAboutPlayerKick(
                planetId,
                senderId,
                targetId,
                targetName,
                members,
                true
        );
    }

    // if the player is on the planet, teleport him to the spawn world
    public static void teleportPlayerAwayFromPlanet(UUID targetId, UUID planetId) {
        final @Nullable Player player = Bukkit.getPlayer(targetId);
        if (player == null) return;

        if (player.getWorld().getName().equals(planetId.toString())) {
            final World spawnWorld = Bukkit.getWorld(WorldManagerConfig.SPAWN_WORLD_NAME.get());
            player.teleportAsync(spawnWorld.getSpawnLocation());
        }
    }

    public static void addDeferredMessageToOfflineMembers(@NotNull Set<UUID> members, @NotNull Component msg, @Nullable String sound, long expiration, @NotNull String type, @NotNull Map<String, String> metadata) {
        final PlayerDeferredMessagesManager deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        final Set<UUID> allOnlinePlayers = playerManager.getOnlinePlayers(true).values().stream()
                .flatMap(biMap -> biMap.keySet().stream())
                .collect(Collectors.toSet());

        final Set<UUID> offlineMembers = new HashSet<>(members);
        offlineMembers.removeAll(allOnlinePlayers);

        // we only want to add messages for offline members
        for (UUID memberId : offlineMembers) {
            final String message = MiniMessage.miniMessage().serialize(msg);
            final DeferredMessage deferredMessage = new DeferredMessage(new ObjectId(), memberId, message, sound, expiration, type, metadata);
            deferredMessagesManager.addValue(memberId, deferredMessage);
        }

        deferredMessagesManager.saveAction();
    }

    public static void notEnoughFundsToWithdrawFromBank(@NotNull Player sender, long planetBankBalance) {
        final MLPSounds sounds = INSTANCE.getSounds();

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_WITHDRAW_NOT_ENOUGH.get(),
                Placeholder.parsed("bank_balance", String.valueOf(planetBankBalance))
        ));

        sounds.get("planet-bank-withdraw-not-enough").play(sender);
    }

    public static void notifyMembersAboutPlanetBankWithdraw(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long planetBankBalance
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String playerName = playerManager.getPlayerNameByIdSafe(playerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_BANK_WITHDRAW_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("bank_balance", String.valueOf(planetBankBalance))
        );
        final String sound = "planet-bank-withdraw-notify-members";

        members.stream()
                .filter(uuid -> !uuid.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    sounds.get(sound).play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bank_withdraw",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    public static void notifySenderAboutPlanetBankWithdraw(
            @NotNull Player sender,
            long planetBankBalance,
            long amount
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_WITHDRAW_SUCCESS.get(),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("bank_balance", String.valueOf(planetBankBalance))
        ));

        sounds.get("planet-bank-withdraw-success").play(sender);
    }

    public static void notEnoughFundsToDepositToBank(@NotNull Player sender, long playerBalance) {
        final MLPSounds sounds = INSTANCE.getSounds();

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_NOT_ENOUGH.get(),
                Placeholder.parsed("player_balance", String.valueOf(playerBalance))
        ));

        sounds.get("planet-bank-deposit-not-enough").play(sender);
    }

    public static void handlePlayerPlanetBankWithdraw(@NotNull Player sender, @NotNull PlanetData planetData, long amount) {
        final UUID playerId = sender.getUniqueId();

        final EconomyContext context = new EconomyContext(EconomyAction.BANK_WITHDRAW);
        if (!MLPEconomyType.MONEY.deposit(playerId, context, amount))
            return;

        if (!planetData.withdrawFromBank(amount)) {
            notEnoughFundsToWithdrawFromBank(sender, planetData.getBankBalance());
            return;
        }

        final UUID planetId = planetData.getPlanetId();
        INSTANCE.getRemotePlanetManager().withdrawRemotePlanetBank(
                sender,
                INSTANCE.getServerId(),
                planetId,
                amount
        );

        notifyMembersAboutPlanetBankWithdraw(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getBankBalance()
        );

        notifySenderAboutPlanetBankWithdraw(
                sender,
                planetData.getBankBalance(),
                amount
        );
    }

    public static void notifyMembersAboutPlanetBankDeposit(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long planetBankBalance
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String playerName = playerManager.getPlayerNameByIdSafe(playerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("bank_balance", String.valueOf(planetBankBalance))
        );
        final String sound = "planet-bank-deposit-notify-members";

        members.stream()
                .filter(uuid -> !uuid.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    sounds.get(sound).play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bank_deposit",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    public static void notifySenderAboutPlanetBankDeposit(
            @NotNull Player sender,
            long planetBankBalance,
            long amount
    ) {
        final MLPSounds sounds = INSTANCE.getSounds();

        sender.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_BANK_DEPOSIT_SUCCESS.get(),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("bank_balance", String.valueOf(planetBankBalance))
        ));

        sounds.get("planet-bank-deposit-success").play(sender);
    }

    public static void handlePlayerPlanetBankDeposit(@NotNull Player sender, @NotNull PlanetData planetData, long amount, long playerBalance) {
        final UUID playerId = sender.getUniqueId();

        final EconomyContext context = new EconomyContext(EconomyAction.BANK_DEPOSIT);
        if (!MLPEconomyType.MONEY.withdraw(playerId, context, amount))
            return;
        if (!planetData.depositToBank(amount)) {
            notEnoughFundsToDepositToBank(sender, playerBalance);
            return;
        }

        final UUID planetId = planetData.getPlanetId();
        INSTANCE.getRemotePlanetManager().depositRemotePlanetBank(
                sender,
                INSTANCE.getServerId(),
                planetId,
                amount
        );

        notifyMembersAboutPlanetBankDeposit(
                planetId,
                planetData.getMembersUUIDs(true),
                playerId,
                amount,
                planetData.getBankBalance()
        );

        notifySenderAboutPlanetBankDeposit(sender, planetData.getBankBalance(), amount);
    }

    public static boolean handleBankLimitExceeded(@NotNull Player player, long bankLimit, long newBankBalance) {
        if (bankLimit < newBankBalance) {
            final MLPSounds sounds = INSTANCE.getSounds();

            player.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_BANK_LIMIT_EXCEEDED.get(),
                    Placeholder.parsed("bank_limit", String.valueOf(bankLimit))
            ));
            sounds.get("planet-bank-limit-exceeded").play(player);

            return true;
        }
        return false;
    }

    public static void notifyMembersAboutBonusPointsPurchase(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long bonusPoints
    ) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        final String playerName = playerManager.getPlayerNameByIdSafe(playerId);

        final MLPSounds sounds = INSTANCE.getSounds();

        final Component msg = ColorUtils.color(
                MLPMessages.BONUS_POINTS_PURCHASE_NOTIFY.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("points_left", String.valueOf(bonusPoints))
        );
        final String sound = "planet-bonus-points-purchase-notify";

        members.stream()
                .filter(uuid -> !uuid.equals(playerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(msg);
                    sounds.get(sound).play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                -1,
                "planet_bonus_points_purchase",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    public static void notifyMembersAboutLevelUp(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull PlanetSkillType skillType,
            @NotNull String subtype,
            int newLevel
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_SKILL_LEVEL_UP.get(),
                Placeholder.parsed("level", newLevel + ""),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(skillType.name().replace("_", " "))),
                Placeholder.parsed("type", subtype));

        final String soundName = "planet-skill-level-up";
        final ConfigSound sound = INSTANCE.getSounds().get(soundName);
        members.stream()
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(message);
                    sound.play(onlineMember);
                });

        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                -1,
                "planet_skill_level_up",
                Map.of(
                        "skill", skillType.name(),
                        "subtype", subtype,
                        "level", newLevel + "",
                        "planetId", planetId.toString()
                )
        );
    }
}
