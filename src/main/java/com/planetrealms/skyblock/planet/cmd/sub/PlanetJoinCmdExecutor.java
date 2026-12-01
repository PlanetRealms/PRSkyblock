package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.event.PlanetMemberAddEvent;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetPlayerInviteAcceptRequest;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetJoinCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final PlanetInvite planetInvite = args.getUnchecked(0);
        assert planetInvite != null;
        final UUID planetId = planetInvite.getPlanetId();

        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-join"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-join", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            // the player is definitely on this server. It's safe to call this since it should
            // already be cached anyway
            final PRPlayer player = PLAYER_MANAGER.getFromCache(playerId);

            final UUID currentMemberPlanetId = player.getMemberPlanet();
            if (currentMemberPlanetId != null) {
                final String ownerName = PLAYER_MANAGER.getPlayerNameByIdSafe(currentMemberPlanetId);
                if (currentMemberPlanetId.equals(planetId)) {
                    sender.sendMessage(ColorUtils.color(
                            PRMessages.PLANET_JOIN_ALREADY_MEMBER.get(),
                            Placeholder.parsed("planet_owner", ownerName)
                    ));
                    SOUNDS.get("planet-join-already-member").play(sender);
                    return;
                }

                sender.sendMessage(ColorUtils.color(
                        PRMessages.PLANET_JOIN_ALREADY_MEMBER_OTHER.get(),
                        Placeholder.parsed("planet_owner", ownerName)
                ));
                SOUNDS.get("planet-join-already-member-other").play(sender);
                return;
            }

            final AtomicBoolean passOwnerChecks = new AtomicBoolean(true);
            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_join_check_own_planet",
                    sender,
                    playerId,
                    planetInstance -> {
                        final var planetData = planetInstance.getPlanetData();
                        if (!passOwnerPreInviteAcceptChecks(
                                RemotePlanetData.of(planetData),
                                sender
                        ))
                            passOwnerChecks.set(false);
                    },
                    (server, remotePlanetData) -> {
                        if (!passOwnerPreInviteAcceptChecks(
                                remotePlanetData,
                                sender
                        ))
                            passOwnerChecks.set(false);
                    },
                    () -> {
                        // player is not on any planet, we can continue
                    },
                    true
            );
            if (!passOwnerChecks.get()) return;

            // we can modify only the player data here
            // for the planet data we need to make sure it's not loaded on a remote server first
            // and either handle it there or handle it here where it is either loaded or will be loaded from the database
            player.setMemberPlanet(planetId);
            PLAYER_MANAGER.saveValue(player);

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_invite_accept",
                    sender,
                    planetId,
                    planetInstance -> {
                        final var planetData = planetInstance.getPlanetData();
                        if (!this.passPreInviteAcceptChecks(
                                RemotePlanetData.of(planetData),
                                sender
                        )) return;

                        handleInviteAccept(planetData, planetInvite);
                    },
                    (server, remotePlanetData) -> {
                        if (!this.passPreInviteAcceptChecks(
                                remotePlanetData,
                                sender
                        )) return;

                        final BackendCommunicator communicator = INSTANCE.getCommunicator();
                        REQUEST_EXECUTOR.forwardBoolean(
                                        targetServer,
                                        new PlanetPlayerInviteAcceptRequest(
                                                planetId,
                                                planetInvite.getRecipientId(),
                                                planetInvite
                                        ),
                                        DebugSourceImpl.PLANET_INVITE,
                                        "accept invite for planet " + planetId
                                )
                                .thenAccept(result -> {
                                    if (result)
                                        PLANET_INVITES_MANAGER.removeFromCache(planetInvite);
                                });
                    },
                    () -> {
                        COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-join", 3000);
                        // FIXME figure out if we still use this message or the other new one
                        //sender.sendMessage(ColorUtils.color(PRMessages.UNKNOWN_PLANET.get()));
                        //SOUNDS.get("unknown-planet").play(sender);
                    },
                    false
            );
        }));
    }

    private boolean passOwnerPreInviteAcceptChecks(
            @NotNull RemotePlanetData remotePlanetData,
            @NotNull Player sender
    ) {
        if (!remotePlanetData.getMembers().isEmpty()) {
            notifySenderAboutNeedingToKickPlanetMembers(sender);
            return false;
        }

        return true;
    }

    private boolean passPreInviteAcceptChecks(
            @NotNull RemotePlanetData remotePlanetData,
            @NotNull Player sender
    ) {
        final int memberLimit = remotePlanetData.getMemberLimit();
        if (memberLimit <= remotePlanetData.getMembers().size()) {
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_MEMBER_LIMIT_REACHED.get(),
                    Placeholder.parsed("limit", String.valueOf(memberLimit))
            ));
            SOUNDS.get("planet-member-limit-reached").play(sender);
            return false;
        }

        return true;
    }

    private static void notifyMembersAboutInviteAccept(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull UUID inviteAccepterId,
            @NotNull String planetOwnerName
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteAccepterId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_JOIN_SUCCESS_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("planet_owner", planetOwnerName)
        );
        final String sound = "planet-join-success-notify-members";

        notifyAllOnlineMembers(members, inviteAccepterId, msg, SOUNDS.get(sound));

        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_join",
                Map.of()
        );
    }

    public static void notifyRecipientAboutInviteAccept(
            @NotNull UUID recipientID,
            @NotNull String planetOwnerName
    ) {
        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(recipientID),
                ColorUtils.color(
                        PRMessages.PLANET_JOIN_SUCCESS.get(),
                        Placeholder.parsed("planet_owner", planetOwnerName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(recipientID),
                SOUNDS.get("planet-join-success")
        );
    }

    private static void notifyEveryoneAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID recipientId,
            @NotNull UUID planetId
    ) {
        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

        notifyRecipientAboutInviteAccept(recipientId, planetOwnerName);

        notifyMembersAboutInviteAccept(
                planetId,
                members,
                recipientId,
                planetOwnerName
        );
    }

    public static boolean handleInviteAccept(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        final UUID planetId = planetData.getPlanetId();
        final UUID recipientId = invite.getRecipientId();

        // If the invite is not found, we cannot accept it
        if (!PLANET_INVITES_MANAGER.remove(invite)) {
            final Player recipientPlayer = Bukkit.getPlayer(recipientId);
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INVITE,
                    recipientPlayer,
                    "Failed to remove invite for planet: " + planetId + " for player: " + recipientId
            );
            return false;
        }

        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        PLANET_INVITES_MANAGER.saveAction();

        /*
         add the recipient to the planet members
         the player data part will be handled on the server where the player executed the command
         and thus where he's currently online
        */
        planetData.addMember(invite.getRecipientId(), new PlanetMember());
        PLANET_DATA_MANAGER.saveValue(planetData);

        notifyEveryoneAboutInviteAccept(
                planetData.getMembersUUIDs(true),
                recipientId,
                planetId
        );

        final PlanetInstance instance = PLANET_MANAGER.get(planetId);

        // call this event locally
        new PlanetMemberAddEvent(instance, invite.getRecipientId()).callEvent();

        /*
         does not need to send any invite modification event to notify other servers, since he's either
         on the same server as the planet is hosted on in which case it's handled locally, or if he's on a remote server
         the invite cache is updated by the RPC response when sending the PlanetPlayerInviteAcceptRequest to the remote server.
        */

        final BackendCommunicator communicator = INSTANCE.getCommunicator();
        // the planet data has changed so we need to notify the remote servers about it so they can update their caches
        communicator.broadcast(new PlanetDataUpdateNotification(RemotePlanetData.of(planetData)));

        return true;
    }

    public static void notifySenderAboutNeedingToKickPlanetMembers(@NotNull Player sender) {
        sender.sendMessage(ColorUtils.color(PRMessages.PLANET_JOIN_KICK_OWN_MEMBERS.get()));
        SOUNDS.get("planet-join-kick-own-members").play(sender);
    }
}