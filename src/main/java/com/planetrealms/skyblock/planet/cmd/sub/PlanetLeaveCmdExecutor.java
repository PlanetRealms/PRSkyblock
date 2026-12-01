package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import com.planetrealms.skyblock.planet.remote.communication.player.member.PlanetPlayerLeaveRequest;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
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
import static com.planetrealms.skyblock.planet.PlanetUtils.*;

public class PlanetLeaveCmdExecutor extends PlanetCommandExecutor {
    private static final BackendRequestExecutor REQUEST_EXECUTOR = INSTANCE.getBackendRequestExecutor();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
        final UUID playerId = sender.getUniqueId();

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-leave", 1500))
            return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-leave"))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            // the player is definitely on this server. It's safe to call this since it should
            // already be cached anyway
            final PRPlayer player = PLAYER_MANAGER.getFromCache(playerId);

            if (player.getMemberPlanet() == null) {
                sender.sendMessage(ColorUtils.color(PRMessages.PLANET_LEAVE_OWNER.get()));
                SOUNDS.get("planet-leave-owner").play(sender);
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

            PLANET_MANAGER.runActionLocalOrRemoteSync(
                    "planet_leave_cmd",
                    sender,
                    planetId,
                    planetInstance -> {
                        final PlanetData planetData = planetInstance.getPlanetData();
                        handlePlayerLeavePlanet(planetData, playerId);
                    },
                    (server, remotePlanetData) -> {
                        
                        REQUEST_EXECUTOR.forwardBoolean(
                                server,
                                new PlanetPlayerLeaveRequest(planetId, sender.getUniqueId()),
                                DebugSourceImpl.PLANET_INSTANCE,
                                "planet leave for " + planetId + " by " + playerId
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-leave", 1500),
                    true
            );
        }));
    }

    public static void notifySenderAboutPlanetLeave(UUID senderId, String planetOwnerName) {
        PLAYER_MANAGER.sendMessageToProxyPlayers(
                Set.of(senderId),
                ColorUtils.color(
                        PRMessages.PLANET_LEAVE_SUCCESS.get(),
                        Placeholder.parsed("planet_owner", planetOwnerName)
                )
        );
        PLAYER_MANAGER.sendSoundToProxyPlayers(
                Set.of(senderId),
                SOUNDS.get("planet-leave-success")
        );
    }

    private static void notifyMembersAboutPlanetLeave(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String planetOwnerName
    ) {
        final String callerName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                PRMessages.PLANET_LEAVE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", callerName),
                Placeholder.parsed("planet_owner", planetOwnerName)
        );
        final String sound = "planet-leave-notify-members";

        notifyAllOnlineMembers(members, callerId, msg, SOUNDS.get(sound));

        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_leave",
                Map.of()
        );
    }

    private static void notifyEveryoneAboutPlanetLeave(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            @NotNull Set<UUID> members
    ) {
        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

        notifySenderAboutPlanetLeave(playerId, planetOwnerName);
        notifyMembersAboutPlanetLeave(
                planetId,
                members,
                playerId,
                planetOwnerName
        );
        TELEPORT_MANAGER.teleportPlayerAwayFromPlanet(playerId, planetId);
        closeMemberSettingsGUI(planetId, playerId);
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

        final UUID planetId = planetData.getPlanetId();

        notifyEveryoneAboutPlanetLeave(
                playerId,
                planetId,
                planetData.getMembersUUIDs(true)
        );

        
        // the planet data has changed so we need to notify the remote servers about it so they can update their caches
        INSTANCE.getCommunicator().broadcast(new PlanetDataUpdateNotification(RemotePlanetData.of(planetData)));
    }
}
