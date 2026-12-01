package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.skyblock.planet.invite.PlanetInviteService;
import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.invite.PlanetInvite;
import com.planetrealms.skyblock.planet.invite.PlanetInvitesManager;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetInviteModificationRequest;
import com.planetrealms.skyblock.planet.remote.communication.player.invite.PlanetPlayerInviteRemoveRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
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
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetDeInviteCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final PlanetInviteService PLANET_INVITE_SERVICE = INSTANCE.getPlanetInviteService();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final PlanetInvite invite = args.getUnchecked(0);
        assert invite != null;

        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-deinvite"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-deinvite", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);
            final UUID targetPlayerId = invite.getRecipientId();
            final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet-deinvite_cmd",
                    sender,
                    planetId,
                    planetInstance -> handleDeInvite(planetInstance.getPlanetData(), invite),
                    (server, remotePlanetData) -> {
                        // player is not invited to the planet
                        if (!PLANET_INVITES_MANAGER.hasInvited(playerId, targetPlayerId)) {
                            System.out.println("INVITE NOT SENT 3 - target player is not invited to the planet according to remote data for planetId: " + planetId + " and targetPlayerId: " + targetPlayerId);
                            sender.sendMessage(ColorUtils.color(
                                    PRMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                                    Placeholder.parsed("player", targetName)
                            ));
                            SOUNDS.get("planet-sent-invite-not-found").play(sender);
                            return;
                        }
                        REQUEST_EXECUTOR.forwardBoolean(
                                        server,
                                        new PlanetPlayerInviteRemoveRequest(
                                                remotePlanetData.getPlanetId(),
                                                playerId,
                                                invite
                                        ),
                                        DebugSourceImpl.PLANET_INVITE,
                                        "remove invite for planet " + remotePlanetData.getPlanetId()
                                ).thenAccept(result -> {
                            if (result)
                                PLANET_INVITES_MANAGER.removeFromCache(invite);
                        });
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-deinvite", 3000),
                    true
            );
        }));
    }

    public static boolean handleDeInvite(PlanetData planetData, PlanetInvite invite) {
        System.out.println("HANDLE DEINVITE SENT FFOR INVITE = " + invite);
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = invite.getPlanetId();
        final UUID inviteRecipientId = invite.getRecipientId();

        final String inviteRecipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteRecipientId);

        // If the invite is not found, we cannot remove it
        if (!PLANET_INVITES_MANAGER.remove(invite)) {
            System.out.println("INVITE NOT SENT 4 - failed to remove invite for planetId: " + planetId + ", senderId: " + inviteSenderId + " and recipientId: " + inviteRecipientId);
            PLAYER_MANAGER.sendMessageToProxyPlayers(
                    Set.of(inviteSenderId),
                    ColorUtils.color(
                            PRMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                            Placeholder.parsed("player", inviteRecipientName)
                    )
            );
            PLAYER_MANAGER.sendSoundToProxyPlayers(
                    Set.of(inviteSenderId),
                    SOUNDS.get("planet-sent-invite-not-found")
            );
            return false;
        }

        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        PLANET_INVITES_MANAGER.saveAction();
        
        // FIXME deferred message for the offline members is never removed?? There already is a way, look at admin planet tag set command
        DEFERRED_MESSAGES_MANAGER.removeDeferredMessages(
                inviteRecipientId,
                "planet_invite",
                Map.of(
                        DeferredMessageMetadataKeys.PLANET_ID, planetId.toString()
                )
        );

        notifyEveryoneAboutDeInvite(
                planetId,
                inviteSenderId,
                inviteRecipientId,
                planetData.getMembersUUIDs(true)
        );

        final var event = new PlanetInviteModificationRequest(
                inviteSenderId,
                invite,
                PlanetInviteModificationRequest.ModificationType.REMOVAL
        );

        final String targetServer = PLAYER_MANAGER.getServerByPlayerId(invite.getRecipientId());
        final String senderServer = PLAYER_MANAGER.getServerByPlayerId(invite.getSenderId());

        // Apply locally if either participant is on this backend.
        final String localServerId = INSTANCE.getServerId();
        final boolean senderOnLocal = senderServer != null && senderServer.equals(localServerId);
        final boolean targetOnLocal = targetServer != null && targetServer.equals(localServerId);

        if (senderOnLocal || targetOnLocal)
            PLANET_INVITE_SERVICE.applyLocally(event);

        // remote: post to sender server and recipient server, avoid double-posting if same server
        if (senderServer != null && !senderServer.equals(localServerId))
            PLANET_INVITE_SERVICE.synchronize(senderServer, event);
        if (targetServer != null && !targetServer.equals(senderServer) && !targetServer.equals(localServerId))
            PLANET_INVITE_SERVICE.synchronize(targetServer, event);

        return true;
    }

    private static void notifyEveryoneAboutDeInvite(
            @NotNull UUID planetId,
            @NotNull UUID inviteSenderId,
            @NotNull UUID inviteRecipientId,
            @NotNull Set<UUID> members
    ) {
        notifySenderAboutInviteRemove(
                inviteSenderId,
                inviteRecipientId
        );

        final String inviteRecipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteRecipientId);
        notifyMembersAboutInviteRemove(
                planetId,
                members,
                inviteSenderId,
                inviteRecipientName
        );
    }

    private static void notifyMembersAboutInviteRemove(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_DEINVITE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("invited_player", targetName)
        );
        final String sound = "planet-deinvite-notify-members";

        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_deinvite",
                Map.of(
                        "playerId", targetName
                )
        );
    }

    public static void notifySenderAboutInviteRemove(
            @NotNull UUID senderId,
            @NotNull UUID targetPlayerId
    ) {
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        PRMessages.PLANET_DEINVITE_SUCCESS.get(),
                        Placeholder.parsed("player", targetName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(senderId),
                SOUNDS.get("planet-deinvite-success")
        );
    }
}
