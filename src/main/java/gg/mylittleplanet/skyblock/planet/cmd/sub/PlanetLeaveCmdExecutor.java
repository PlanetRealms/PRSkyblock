package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.player.tp.PlayerTeleportManager;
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
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.*;

public class PlanetLeaveCmdExecutor extends PlanetCommandExecutor {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlayerTeleportManager TELEPORT_MANAGER = INSTANCE.getPlayerTeleportManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-leave", 1500))
            return;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-leave"))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            // the player is definitely on this server. It's safe to call this since it should
            // already be cached anyway
            final MLPPlayer player = PLAYER_MANAGER.getFromCache(playerId);

            if (player.getMemberPlanet() == null) {
                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_LEAVE_OWNER.get()));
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

                        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                        remoteEventBus.post(new RemotePlanetPlayerLeaveEvent(
                                planetId,
                                playerId,
                                SERVER_ID
                        ));
                    },
                    (server, remotePlanetData) -> {
                        REMOTE_PLANET_MANAGER.leaveRemovePlanet(sender, server, planetId);
                        notifyEveryoneAboutPlanetLeave(
                                playerId,
                                planetId,
                                remotePlanetData.getMembersUUIDs(true),
                                true
                        );
                    },
                    () -> COOLDOWN_MANAGER.addActionCooldown(sender, "planet-leave", 1500)
            );
        }));
    }

    public static void notifySenderAboutPlanetLeave(UUID senderId, String planetOwnerName) {
        final Player sender = Bukkit.getPlayer(senderId);

        if (sender != null) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_LEAVE_SUCCESS.get(),
                    Placeholder.parsed("planet_owner", planetOwnerName)
            ));
            SOUNDS.get("planet-leave-success").play(sender);
        }
    }

    public static void notifyMembersAboutPlanetLeave(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId,
            @NotNull String planetOwnerName,
            boolean deferredMessages
    ) {
        final String callerName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        final Component msg = ColorUtils.color(
                MLPMessages.PLANET_LEAVE_NOTIFY_MEMBERS.get(),
                Placeholder.parsed("player", callerName),
                Placeholder.parsed("planet_owner", planetOwnerName)
        );
        final String sound = "planet-leave-notify-members";

        notifyLocalMembers(members, callerId, msg, SOUNDS.get(sound));

        if (deferredMessages) {
            addDeferredMessageToOfflineMembers(
                    members,
                    msg,
                    sound,
                    -1,
                    "planet_leave",
                    Map.of()
            );
        }
    }

    public static void notifyEveryoneAboutPlanetLeave(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            boolean deferredMessages
    ) {
        final String planetOwnerName = PLAYER_MANAGER.getPlayerNameByIdSafe(planetId);

        notifySenderAboutPlanetLeave(playerId, planetOwnerName);
        notifyMembersAboutPlanetLeave(
                members,
                playerId,
                planetOwnerName,
                deferredMessages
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
                planetData.getMembersUUIDs(true),
                true
        );

        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        // the planet data has changed so we need to notify the remote servers about it so they can update their caches
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(planetData)));
    }
}
