package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.config.PlanetGlobalConfig;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetMember;
import com.planetrealms.skyblock.planet.remote.event.player.invite.RemotePlanetInviteModificationEvent;
import com.planetrealms.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetInviteCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemoteEventBus REMOTE_EVENT_BUS = INSTANCE.getRemoteEventBus();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final String targetName = args.getUnchecked(0);
        assert targetName != null;

        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-invite"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-invite", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final UUID targetPlayerId = PLAYER_MANAGER.getPlayerIdByName(targetName);

            // don't allow inviting owner of the planet
            if (targetPlayerId.equals(planetId)) {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.PLANET_INVITE_OWNER.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("planet-invite-owner").play(sender);
                return;
            }

            if (PLANET_INVITES_MANAGER.getInvitesForSender(planetId).size() >= PlanetGlobalConfig.PlanetInvite.MAX_INVITES_PER_SENDER.get()) {
                sender.sendMessage(ColorUtils.color(
                        PRMessages.PLANET_INVITE_TOO_MANY_PENDING.get()
                ));
                SOUNDS.get("planet-invite-too-many-pending").play(sender);
                return;
            }

            final PlanetInvite invite = new PlanetInvite(
                    planetId,
                    playerId,
                    targetPlayerId
            );

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_invite_cmd",
                    sender,
                    planetId,
                    planetInstance -> {
                        if (!this.passPreInviteSendChecks(
                                sender,
                                RemotePlanetData.of(planetInstance.getPlanetData()),
                                targetPlayerId
                        )) return;

                        handleInviteSend(planetInstance.getPlanetData(), invite);
                    },
                    (server, remotePlanetData) -> {
                        if (!this.passPreInviteSendChecks(
                                sender,
                                remotePlanetData,
                                targetPlayerId
                        )) return;

                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                        remoteEventBus.postToServerAndWaitForResponse(
                                        new RemotePlanetPlayerInviteSentEvent(
                                                remotePlanetData.getPlanetId(),
                                                playerId,
                                                invite
                                        ),
                                        server
                                )
                                .thenAccept(result -> {
                                    if (result)
                                        PLANET_INVITES_MANAGER.addToCache(invite);
                                });
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-invite", 3000),
                    true
            );
        }));
    }

    private boolean passPreInviteSendChecks(Player sender,
                                            RemotePlanetData remotePlanetData,
                                            UUID targetPlayerId
    ) {
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        // player already invited to the planet
        if (PLANET_INVITES_MANAGER.hasInvited(sender.getUniqueId(), targetPlayerId)) {
            System.out.println("ALREADY INVITED 1");
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_INVITE_ALREADY_INVITED.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("planet-invite-already-invited").play(sender);
            return false;
        }

        final RemotePlanetMember remoteTargetMember = remotePlanetData.getMembers().get(targetPlayerId);

        // player already member of the planet
        if (remoteTargetMember != null) {
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_INVITE_ALREADY_MEMBER.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("planet-invite-already-member").play(sender);
            return false;
        }

        // if player is a member and not owner do a permission check
        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                sender,
                remotePlanetData,
                PlanetMemberSettingImpl.INVITE_MEMBERS
        )) return false;

        // warn the sender about member limit reached
        if (remotePlanetData.getMembers().size() >= remotePlanetData.getUpgrades().getMemberLimit()) {
            sender.sendMessage(ColorUtils.color(
                    PRMessages.PLANET_INVITE_MEMBER_LIMIT.get()
            ));
            SOUNDS.get("planet-invite-member-limit").play(sender);
        }

        return true;
    }

    private static void notifyMembersAboutInviteSent(
            @NotNull PlanetInvite invite,
            @NotNull Set<UUID> members
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID callerId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_INVITE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("invited_player", targetName)
        );
        final String sound = "planet-invite-notify-members";

        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                null,
                "planet_invite",
                Map.of(
                        "planetId", planetId.toString()
                )
        );
    }

    public static void handleRecipientInviteReceive(
            @NotNull PlanetInvite invite
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID targetPlayerId = invite.getRecipientId();

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_INVITE_RECEIVED.get(),
                Placeholder.parsed("planet_owner", planetOwnerName),
                Placeholder.parsed("sender", targetName)
        );
        final String sound = "planet-invite-received";

        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(targetPlayerId),
                msg
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(targetPlayerId),
                SOUNDS.get(sound)
        );

        addDeferredMessageToOfflineMembers(
                Set.of(targetPlayerId),
                msg,
                sound,
                invite.getExpiresAt(),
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
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        PRMessages.PLANET_INVITE_SUCCESS.get(),
                        Placeholder.parsed("planet_owner", planetOwnerName),
                        Placeholder.parsed("player", targetName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(Set.of(senderId), SOUNDS.get("planet-invite-success"));
    }

    private static void notifyEveryoneAboutInviteSent(
            @NotNull PlanetInvite invite,
            @NotNull Set<UUID> members
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID senderId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        notifySenderAboutInviteSent(
                senderId,
                targetPlayerId,
                planetId
        );

        handleRecipientInviteReceive(invite);

        notifyMembersAboutInviteSent(
                invite,
                members
        );
    }

    public static void handleInviteSend(
            @NotNull PlanetData planetData,
            @NotNull PlanetInvite invite
    ) {
        System.out.println("HANDLE INVITE SENT FOR INVITE = " + invite);

        PLANET_INVITES_MANAGER.add(invite);
        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        PLANET_INVITES_MANAGER.saveAction();

        notifyEveryoneAboutInviteSent(
                invite,
                planetData.getMembersUUIDs(true)
        );

        final String targetServer = PLAYER_MANAGER.getServerByPlayerId(invite.getRecipientId());

        // if the recipient is on another server, send a remote event to that server so it can update the invites cache
        // for that player and show the invite if they are online
        if (!INSTANCE.getServerId().equals(targetServer) && targetServer != null)
            REMOTE_EVENT_BUS.postToServer(
                    new RemotePlanetInviteModificationEvent(
                            invite.getSenderId(),
                            invite,
                            RemotePlanetInviteModificationEvent.ModificationType.ADDITION
                    ),
                    targetServer
            );
    }
}
