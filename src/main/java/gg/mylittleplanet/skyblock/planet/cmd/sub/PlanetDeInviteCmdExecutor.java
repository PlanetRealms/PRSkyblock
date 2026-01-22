package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyAllOnlineMembers;

public class PlanetDeInviteCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final String SERVER_ID = INSTANCE.getServerId();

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
                        if (!remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                            sender.sendMessage(ColorUtils.color(
                                    MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                                    Placeholder.parsed("player", targetName)
                            ));
                            SOUNDS.get("planet-sent-invite-not-found").play(sender);
                            return;
                        }

                        REMOTE_PLANET_MANAGER.removeRemotePlanetInvite(
                                remotePlanetData.getPlanetId(),
                                sender.getUniqueId(),
                                invite,
                                server
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-deinvite", 3000)
            );
        }));
    }

    public static boolean handleDeInvite(PlanetData planetData, PlanetInvite invite) {
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = invite.getPlanetId();
        final UUID inviteRecipientId = invite.getRecipientId();

        final String inviteRecipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteRecipientId);

        // If the invite is not found, we cannot remove it
        if (!PLANET_INVITES_MANAGER.removeValue(planetId, invite)) {
            System.out.println("2");
            PLAYER_MANAGER.sendMessageToProxyPlayers(
                    Set.of(inviteSenderId),
                    ColorUtils.color(
                            MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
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

        DEFERRED_MESSAGES_MANAGER.removeDeferredMessages(
                inviteRecipientId,
                "planet_invite",
                Map.of(
                        "planetId", planetId.toString()
                )
        );

        notifyEveryoneAboutDeInvite(
                inviteSenderId,
                inviteRecipientId,
                planetData.getMembersUUIDs(true),
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        final EventBus<RabbitEvent> localEventBus = INSTANCE.getLocalEventBus();

        final String targetPlayerServer = PLAYER_MANAGER.getServerByPlayerId(invite.getRecipientId());
        if (targetPlayerServer == null || targetPlayerServer.equals(SERVER_ID))
            localEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                    planetId,
                    inviteSenderId,
                    invite,
                    RemotePlanetPlayerInviteRemoveEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
            ));
        else
            remoteEventBus.postToServer(
                    new RemotePlanetPlayerInviteRemoveEvent(
                            planetId,
                            inviteSenderId,
                            invite,
                            RemotePlanetPlayerInviteRemoveEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
                    ),
                    targetPlayerServer
            );

        // the planet data has technically not changed but the remote planet data holds the invites so we need to update it
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

        return true;
    }

    // FIXME should also notify the invite recipient if they are online and if not offline it should remove the deferred messages.
    //  I thought that was already done but doesn't seem like that. Test for that first
    private static void notifyEveryoneAboutDeInvite(
            @NotNull UUID inviteSenderId,
            @NotNull UUID inviteRecipientId,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        notifySenderAboutInviteRemove(
                inviteSenderId,
                inviteRecipientId
        );

        final String inviteRecipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteRecipientId);
        notifyMembersAboutInviteRemove(
                members,
                inviteSenderId,
                inviteRecipientName,
                deferredMessages
        );
    }

    private static void notifyMembersAboutInviteRemove(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String targetName,
            boolean deferredMessages
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_DEINVITE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("invited_player", targetName)
        );
        final String sound = "planet-deinvite-notify-members";

        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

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
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        MLPMessages.PLANET_DEINVITE_SUCCESS.get(),
                        Placeholder.parsed("player", targetName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(senderId),
                SOUNDS.get("planet-deinvite-success")
        );
    }
}
