package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteSentEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

// FIXME add limit of sent pending invites? maybe?
public class PlanetInviteCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetInvitesManager PLANET_INVITES_MANAGER = INSTANCE.getPlanetInvitesManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final RemoteEventBus REMOTE_EVENT_BUS = INSTANCE.getRemoteEventBus();
    private static final EventBus<RabbitEvent> LOCAL_EVENT_BUS = INSTANCE.getLocalEventBus();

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
                MLPMessages.PLANET_INVITE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("invited_player", targetName)
        );
        final String sound = "planet-invite-notify-members";

        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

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

    public static void handleRecipientInviteReceive(
            @NotNull PlanetInvite invite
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

        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        MLPMessages.PLANET_INVITE_SUCCESS.get(),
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
        final UUID planetId = invite.getPlanetId();

        PLANET_INVITES_MANAGER.addValue(planetId, invite);
        // make sure to save the changes to the DB so other servers can re-fetch the invites appropriately
        PLANET_INVITES_MANAGER.saveAction();

        notifyEveryoneAboutInviteSent(
                invite,
                planetData.getMembersUUIDs(true)
        );

        final String targetServer = PLAYER_MANAGER.getServerByPlayerId(invite.getRecipientId());
        final String senderServer = PLAYER_MANAGER.getServerByPlayerId(invite.getSenderId());
        final var event = new RemotePlanetPlayerInviteSentEvent(
                planetId,
                invite.getSenderId(),
                invite,
                RemotePlanetPlayerInviteSentEvent.HandlingType.LOAD_INVITES_FOR_RECIPIENT
        );

        // only post locally if at least one of the involved players is on this proxy
        // replace `getLocalServerId()` with your actual method to obtain this server's id if different
        final String localServerId = INSTANCE.getServerId();
        final boolean senderOnLocal = senderServer != null && senderServer.equals(localServerId);
        final boolean targetOnLocal = targetServer != null && targetServer.equals(localServerId);

        if (senderOnLocal || targetOnLocal) {
            LOCAL_EVENT_BUS.post(event);
        }

        // remote: post to sender server and recipient server, avoid double-posting if same server
        if (senderServer != null)
            REMOTE_EVENT_BUS.postToServer(event, senderServer);
        if (targetServer != null && !targetServer.equals(senderServer))
            REMOTE_EVENT_BUS.postToServer(event, targetServer);

        // the planet data has technically not changed but the remote planet data holds the invites so we need to update it
        REMOTE_EVENT_BUS.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }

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
                        remoteEventBus.postToServer(
                                new RemotePlanetPlayerInviteSentEvent(
                                        remotePlanetData.getPlanetId(),
                                        playerId,
                                        invite,
                                        RemotePlanetPlayerInviteSentEvent.HandlingType.SEND_INVITE
                                ),
                                server
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-invite", 3000)
            );
        }));
    }

    private boolean passPreInviteSendChecks(Player sender,
                                            RemotePlanetData remotePlanetData,
                                            UUID targetPlayerId
    ) {
        final String targetName = PLAYER_MANAGER.getPlayerNameByIdSafe(targetPlayerId);

        // player already invited to the planet
        if (remotePlanetData.getInvitedMembers().contains(targetPlayerId)) {
            System.out.println("ALREADY INVITED 1");
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_ALREADY_INVITED.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("planet-invite-already-invited").play(sender);
            return false;
        }

        final RemotePlanetMember remoteTargetMember = remotePlanetData.getMembers().get(targetPlayerId);

        // player already member of the planet
        if (remoteTargetMember != null) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_INVITE_ALREADY_MEMBER.get(),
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
                    MLPMessages.PLANET_INVITE_MEMBER_LIMIT.get()
            ));
            SOUNDS.get("planet-invite-member-limit").play(sender);
        }

        return true;
    }
}
