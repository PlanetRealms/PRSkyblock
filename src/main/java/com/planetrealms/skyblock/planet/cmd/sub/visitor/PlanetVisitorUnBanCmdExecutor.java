package com.planetrealms.skyblock.planet.cmd.sub.visitor;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.remote.communication.player.visitor.PlanetVisitorUnBanRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessageMetadataKeys;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.player.tp.PlayerTeleportManager;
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
import static com.planetrealms.skyblock.planet.PlanetUtils.closeMemberSettingsGUI;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetVisitorUnBanCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-visitor-unban"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-visitor-unban", 1000))
            return;

        final UUID visitorId = args.getUnchecked(0);

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_visitor_unban_cmd",
                    sender,
                    planetId,
                    planet -> handleVisitorUnBan(planet, playerId, visitorId),
                    (server, remotePlanetData) -> {
                        
                        REQUEST_EXECUTOR.forwardBoolean(
                                server,
                                new PlanetVisitorUnBanRequest(planetId, playerId, visitorId),
                                DebugSourceImpl.PLANET_INSTANCE,
                                "visitor unban for " + visitorId + " on planet " + planetId
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-visitor-unban", 3000),
                    true
            );
        }));
    }

    public static void notifyUnBannedVisitor(
            @NotNull UUID planetId,
            @NotNull UUID senderId,
            @NotNull UUID visitorId
    ) {
        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(senderId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_VISITOR_UNBANNED_NOTIFY.get(),
                Placeholder.parsed("planet_owner", planetOwnerName),
                Placeholder.parsed("player", senderName)
        );
        final String sound = "planet-visitor-unbanned-notify";
        final Map<String, String> metadata = Map.of(
                DeferredMessageMetadataKeys.PLANET_ID, planetId.toString(),
                DeferredMessageMetadataKeys.VISITOR_ID, visitorId.toString()
        );

        if (!PLAYER_MANAGER.isOnline(visitorId)) {
            /*
             Only defer unban message if there was no pending ban message to cancel, which means the player knew about the ban
             (was online at that time or already read the deferred ban message).
             If they are currently offline and had a pending ban message, cancelling it leaves net-zero notifications.
            */
            DEFERRED_MESSAGES_MANAGER.cancelOppositeOrAddDeferredMessageIfOffline(
                    visitorId,
                    msg,
                    sound,
                    null,
                    "planet_visitor_unban_notification",
                    "planet_visitor_ban_notification",
                    metadata
            );
            return;
        }

        DEFERRED_MESSAGES_MANAGER.removeDeferredMessagesAsync(
                visitorId,
                "planet_visitor_ban_notification",
                metadata
        );

        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(visitorId),
                msg
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(visitorId),
                SOUNDS.get(sound)
        );
    }

    public static void notifySenderAndMembersAboutVisitorUnBan(
            @NotNull UUID planetId,
            @NotNull UUID senderId,
            @NotNull UUID targetId,
            @NotNull String targetName,
            @NotNull Set<UUID> members
    ) {
        notifySenderAboutVisitorUnBan(senderId, targetName);

        notifyMembersAboutVisitorUnBan(
                planetId,
                members,
                senderId,
                targetId,
                targetName
        );

        TELEPORT_MANAGER.teleportPlayerAwayFromPlanet(targetId, planetId);
        closeMemberSettingsGUI(planetId, targetId);
    }

    public static void notifySenderAboutVisitorUnBan(@NotNull UUID senderId, @NotNull String visitorName) {
        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        PRMessages.PLANET_VISITOR_UNBANNED.get(),
                        Placeholder.parsed("player", visitorName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(senderId),
                SOUNDS.get("planet-visitor-unbanned")
        );
    }

    private static void notifyMembersAboutVisitorUnBan(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull UUID visitorId,
            @NotNull String targetName
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_VISITOR_UNBANNED_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", senderName),
                Placeholder.parsed("unbanned_player", targetName)
        );
        final String sound = "planet-visitor-unbanned-notify-members";
        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

        DEFERRED_MESSAGES_MANAGER.cancelOppositeOrAddDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_visitor_unban_notify_members",
                "planet_visitor_ban_notify_members",
                Map.of(
                        DeferredMessageMetadataKeys.VISITOR_ID, visitorId.toString()
                )
        );
    }

    public static void handleVisitorUnBan(@NotNull PlanetInstance planet, @NotNull UUID senderId, @NotNull UUID visitorId) {
        planet.unBanVisitor(visitorId);

        final UUID planetId = planet.getPlanetId();
        final String visitorName = PLAYER_MANAGER.getPlayerNameByIdSafe(visitorId);

        notifyUnBannedVisitor(
                planetId,
                senderId,
                visitorId
        );

        notifySenderAndMembersAboutVisitorUnBan(
                planetId,
                senderId,
                visitorId,
                visitorName,
                planet.getPlanetData().getMembersUUIDs(true)
        );
    }
}
