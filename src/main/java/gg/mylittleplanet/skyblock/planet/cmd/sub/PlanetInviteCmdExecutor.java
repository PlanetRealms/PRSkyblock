package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyMembers;

public class PlanetInviteCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void run(Player sender, CommandArguments args) {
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
                        MLPMessages.PLANET_INVITE_OWNER.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("planet-invite-owner").play(sender);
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

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer != null) {
                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);

                // player already invited to the planet
                if (remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_ALREADY_INVITED.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    SOUNDS.get("planet-invite-already-invited").play(sender);
                    return;
                }

                final RemotePlanetMember remoteTargetMember = remotePlanetData.getMembers().get(targetPlayerId);

                // player already member of the planet
                if (remoteTargetMember != null) {
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_ALREADY_MEMBER.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    SOUNDS.get("planet-invite-already-member").play(sender);
                    return;
                }

                // if player is a member and not owner do a permission check
                if (!PlanetMemberPermissionCheck.passPermissionCheck(
                        sender,
                        remotePlanetData,
                        PlanetMemberSettingImpl.INVITE_MEMBERS
                )) return;

                REMOTE_PLANET_MANAGER.inviteRemotePlanetPlayer(sender, targetServer, playerId, invite);

                notifyEveryoneAboutInviteSent(
                        invite,
                        remotePlanetData.getMembersUUIDs(true),
                        true
                );

                // warn the sender about member limit reached
                if (remotePlanetData.getMembers().size() >= remotePlanetData.getUpgrades().getMemberLimit()) {
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_INVITE_MEMBER_LIMIT.get()
                    ));
                    SOUNDS.get("planet-invite-member-limit").play(sender);
                }

                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.getWithMessage(sender, planetId, false);
            if (planetData == null) {
                COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-invite", 3000);
                return;
            }

            // player already invited to the planet
            if (planetData.getMembersUUIDs(false).contains(targetPlayerId)) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_INVITE_ALREADY_MEMBER.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("planet-invite-already-member").play(sender);
                return;
            }


            final List<PlanetInvite> planetInvites = PLANET_INVITES_MANAGER.get(planetId);

            // player already invited to the planet
            if (planetInvites != null && planetInvites.stream()
                    .anyMatch(planetInvite -> planetInvite.getRecipientId().equals(targetPlayerId))
            ) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_INVITE_ALREADY_INVITED.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("planet-invite-already-invited").play(sender);
                return;
            }

            if (!PlanetMemberPermissionCheck.passPermissionCheck(
                    sender,
                    planetData,
                    PlanetMemberSettingImpl.INVITE_MEMBERS
            )) return;

            handleInviteSend(planetData, invite);

            // warn the sender about member limit reached
            if (planetData.getMembers().size() >= planetData.getUpgrades().getMemberLimit()) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_INVITE_MEMBER_LIMIT.get()
                ));
                SOUNDS.get("planet-invite-member-limit").play(sender);
            }

            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.post(new RemotePlanetPlayerInviteSentEvent(
                    planetId,
                    playerId,
                    invite,
                    SERVER_ID
            ));
        }));
    }

    public static void notifyMembersAboutInviteSent(
            @NotNull PlanetInvite invite,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final UUID planetId = invite.getPlanetId();
        final UUID callerId = invite.getSenderId();
        final UUID targetPlayerId = invite.getRecipientId();

        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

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

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_INVITE_RECEIVED.get(),
                Placeholder.parsed("planet_owner", planetOwnerName),
                Placeholder.parsed("sender", targetName)
        );
        final String sound = "planet-invite-received";

        final Player targetBukkitPlayer = Bukkit.getPlayer(targetPlayerId);
        if (targetBukkitPlayer != null && targetBukkitPlayer.isOnline()) {

            targetBukkitPlayer.sendMessage(msg);
            SOUNDS.get(sound).play(targetBukkitPlayer);

            /*
             we need to load the invites again for the player because he can be on
             a remote server where the invites might not be loaded. Also we have just added
             a new invite to the DB so we just need to make sure the player has the latest invites
             in the memory cache
            */
            PLANET_INVITES_MANAGER.loadInvitesForRecipient(targetPlayerId);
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
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

        final Player senderBukkitPlayer = Bukkit.getPlayer(senderId);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_SUCCESS.get(),
                    Placeholder.parsed("planet_owner", planetOwnerName),
                    Placeholder.parsed("player", targetName)
            ));

            SOUNDS.get("planet-invite-success").play(senderBukkitPlayer);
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

        PLANET_INVITES_MANAGER.addValue(planetId, invite);
        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        PLANET_INVITES_MANAGER.saveAction();

        notifyEveryoneAboutInviteSent(
                invite,
                planetData.getMembersUUIDs(true),
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has technically not changed but the remote planet data holds the invites so we need to update it
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }
}
