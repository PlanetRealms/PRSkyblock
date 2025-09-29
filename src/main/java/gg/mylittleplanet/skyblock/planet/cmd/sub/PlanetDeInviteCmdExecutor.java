package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteRemoveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyMembers;

public class PlanetDeInviteCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    @Override
    public void run(Player sender, CommandArguments args) {
        final PlanetInvite invite = args.getUnchecked(0);
        assert invite != null;

        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-deinvite"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-deinvite", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final UUID targetPlayerId = invite.getSenderId();

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            // If the planet is loaded on a remote server, de-invite the player there
            if (targetServer != null) {
                final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);

                // player is not invited to the planet
                if (!remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    SOUNDS.get("planet-sent-invite-not-found").play(sender);
                    return;
                }

                REMOTE_PLANET_MANAGER.deInviteRemotePlanetPlayer(sender, targetServer, planetId, invite);

                notifyEveryoneAboutDeInvite(
                        playerId,
                        targetPlayerId,
                        remotePlanetData.getMembersUUIDs(true),
                        true
                );

                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.getWithMessage(sender, planetId, false);

            if (planetData == null) {
                COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-deinvite", 3000);
                return;
            }

            if (handleDeInvite(planetData, invite)) {
                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                remoteEventBus.post(new RemotePlanetPlayerInviteRemoveEvent(
                        planetId,
                        playerId,
                        invite,
                        SERVER_ID
                ));
            }
        }));
    }

    public static boolean handleDeInvite(PlanetData planetData, PlanetInvite invite) {
        final UUID inviteSenderId = invite.getSenderId();
        final UUID planetId = invite.getPlanetId();
        final UUID inviteRecipientId = invite.getRecipientId();

        final String inviteRecipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteRecipientId);

        // If the invite is not found, we cannot remove it
        if (!PLANET_INVITES_MANAGER.removeValue(planetId, invite)) {
            final Player sender = Bukkit.getPlayer(inviteSenderId);
            if (sender != null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_SENT_INVITE_NOT_FOUND.get(),
                        Placeholder.parsed("player", inviteRecipientName)
                ));
                SOUNDS.get("planet-sent-invite-not-found").play(sender);
            }
            return false;
        }

        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        PLANET_INVITES_MANAGER.saveAction();

        DEFERRED_MESSAGES_MANAGER.removePlanetInviteMessages(inviteRecipientId, planetId);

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

        final String inviteRecipientName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteRecipientId);
        notifyMembersAboutInviteRemove(
                members,
                inviteSenderId,
                inviteRecipientName,
                deferredMessages
        );
    }

    public static void notifyMembersAboutInviteRemove(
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
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);

        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_DEINVITE_SUCCESS.get(),
                    Placeholder.parsed("player", targetName)
            ));

            SOUNDS.get("planet-deinvite-success").play(senderBukkitPlayer);
        }
    }
}
