package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberAddEvent;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.invite.RemotePlanetPlayerInviteAcceptEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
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

public class PlanetJoinCmdExecutor implements PlayerCommandExecutor {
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
            final MLPPlayer player = PLAYER_MANAGER.getFromCache(playerId);

            final String playerPlanetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(playerId);
            // If the planet is loaded on a remote server
            if (playerPlanetServer != null) {
                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(playerPlanetServer, playerId);

                if (!remotePlanetData.getMembers().isEmpty()) {
                    notifySenderAboutNeedingToKickPlanetMembers(sender);
                    return;
                }
            } else {
                final PlanetData planetData = PLANET_DATA_MANAGER.get(playerId, false);

                if (planetData != null && !planetData.getMembers().isEmpty()) {
                    notifySenderAboutNeedingToKickPlanetMembers(sender);
                    return;
                }
            }

            // we can modify only the player data here
            // for the planet data we need to make sure it's not loaded on a remote server first
            // and either handle it there or handle it here where it is either loaded or will be loaded from the database
            player.setMemberPlanet(planetId);
            PLAYER_MANAGER.saveValue(player);

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            // If the planet is loaded on a remote server, accept the invite there
            if (targetServer != null) {
                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);
                final int memberLimit = remotePlanetData.getUpgrades().getMemberLimit();

                if (memberLimit <= remotePlanetData.getMembers().size()) {
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_MEMBER_LIMIT_REACHED.get(),
                            Placeholder.parsed("limit", String.valueOf(memberLimit))
                    ));
                    SOUNDS.get("planet-member-limit-reached").play(sender);
                    return;
                }

                REMOTE_PLANET_MANAGER.acceptRemotePlanetInvite(planetInvite, targetServer);
                PLANET_INVITES_MANAGER.removeFromCache(planetId, planetInvite);

                notifyEveryoneAboutInviteAccept(
                        remotePlanetData.getMembersUUIDs(true),
                        playerId,
                        planetId,
                        true
                );
                return;
            }

            final PlanetData planetData = PLANET_DATA_MANAGER.get(planetId, false);
            if (planetData == null) {
                COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-join", 3000);
                sender.sendMessage(ColorUtils.color(MLPMessages.UNKNOWN_PLANET.get()));
                SOUNDS.get("unknown-planet").play(sender);
                return;
            }

            final int memberLimit = planetData.getUpgrades().getMemberLimit();
            if (memberLimit <= planetData.getMembers().size()) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_MEMBER_LIMIT_REACHED.get(),
                        Placeholder.parsed("limit", String.valueOf(memberLimit))
                ));
                SOUNDS.get("planet-member-limit-reached").play(sender);
                return;
            }

            // player is not invited to the planet
            if (!handleInviteAccept(planetData, planetInvite)) {
                final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLANET_RECEIVED_INVITE_NOT_FOUND.get(),
                        Placeholder.parsed("planet_owner", planetOwnerName)
                ));
                SOUNDS.get("planet-received-invite-not-found").play(sender);
                return;
            }

            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.post(new RemotePlanetPlayerInviteAcceptEvent(
                    planetId,
                    playerId,
                    SERVER_ID,
                    planetInvite
            ));
        }));
    }

    public static void notifyMembersAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID inviteAccepterId,
            @NotNull String planetOwnerName,
            boolean deferredMessages
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(inviteAccepterId);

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
        final Player senderBukkitPlayer = Bukkit.getPlayer(recipientID);
        if (senderBukkitPlayer != null) {
            senderBukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_JOIN_SUCCESS.get(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            SOUNDS.get("planet-join-success").play(senderBukkitPlayer);
            // teleport to the planet
            TASK_SCHEDULER.schedule(Tasks.later(INSTANCE, 20L, ctx ->
                    senderBukkitPlayer.performCommand("planet home")
            ));
        }
    }

    public static void notifyEveryoneAboutInviteAccept(
            @NotNull Set<UUID> members,
            @NotNull UUID recipientId,
            @NotNull UUID planetId,
            boolean deferredMessages
    ) {
        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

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

        // If the invite is not found, we cannot accept it
        if (!PLANET_INVITES_MANAGER.removeValue(planetId, invite)) {
            final Player recipientPlayer = Bukkit.getPlayer(recipientId);
            ErrorLog.unexpectedError(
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
        planetData.getMembers().put(invite.getRecipientId(), new PlanetMember());
        PLANET_DATA_MANAGER.saveValue(planetData);

        notifyEveryoneAboutInviteAccept(
                planetData.getMembersUUIDs(true),
                recipientId,
                planetId,
                true
        );

        // call this event locally
        new PlanetMemberAddEvent(planetData, invite.getRecipientId()).callEvent();

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has changed so we need to notify the remote servers about it so they can update their caches
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));

        return true;
    }

    public static void notifySenderAboutNeedingToKickPlanetMembers(@NotNull Player sender) {
        sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_JOIN_KICK_OWN_MEMBERS.get()));
        SOUNDS.get("planet-join-kick-own-members").play(sender);
    }
}