package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.ForwardRemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerWarpEvent;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetWarpCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final String SERVER_ID = INSTANCE.getServerId();
    private static final RemoteServerManager SERVER_MANAGER = INSTANCE.getRemoteServerManager();
    private static final ForwardRemotePlanetManager FORWARD_REMOTE_PLANET_MANAGER = INSTANCE.getForwardRemotePlanetManager();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        final UUID senderId = sender.getUniqueId();

        final String targetName = args.getUnchecked(0);
        assert targetName != null;

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-warp"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-warp", 1500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID targetPlayerId = PLAYER_MANAGER.getPlayerIdByName(targetName);
            // player doesn't have a planet created yet
            if (targetPlayerId == null) {
                sender.sendMessage(ColorUtils.color(
                        MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                        Placeholder.parsed("player", targetName)
                ));
                SOUNDS.get("player-planet-not-found").play(sender);
                return;
            }
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(targetPlayerId);
            
            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);

            // If the planet is loaded on a remote server, warp to it there
            if (targetServer != null) {
                final RemotePlanetData remotePlanetData = REMOTE_PLANET_MANAGER.getPlanetDataByPlanetId(targetServer, planetId);
                this.handleRemoteWarp(sender, targetName, targetServer, remotePlanetData);
                return;
            }

            if (!MLPConfig.CAN_HOST_PLANETS.get()) {
                final Optional<RemoteServerData> server = SERVER_MANAGER.findHostModeServer();
                if (server.isEmpty()) {
                    sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
                    ErrorLog.unexpectedError("Unable to find an available server for creating a planet.");
                    return;
                }

                final String serverId = server.get().serverId();
                FORWARD_REMOTE_PLANET_MANAGER.forwardPlanetLoad(serverId, planetId)
                        .thenAccept(remotePlanetData ->
                                this.handleRemoteWarp(sender, targetName, serverId, remotePlanetData)
                        );
                return;
            }

            // If the planet is not loaded on a remote server try to see if it's loaded on this server
            // If the planet is not even here it will load it from the database on this server
            PLANET_MANAGER.resolveLocalPlanetInstanceAsync(sender, planetId).thenAccept(planet -> {
                if (planet == null) {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-warp", 3000);
                    sender.sendMessage(ColorUtils.color(
                            MLPMessages.PLAYER_PLANET_NOT_FOUND.get(),
                            Placeholder.parsed("player", targetName)
                    ));
                    SOUNDS.get("player-planet-not-found").play(sender);
                    return;
                }

                if (handlePlayerWarp(sender, planet, targetName)) {
                    final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                    remoteEventBus.post(new RemotePlanetPlayerWarpEvent(
                            planetId,
                            senderId,
                            SERVER_ID
                    ));
                }
            }).exceptionally(throwable -> {
                ErrorLog.unexpectedError(sender, "Error while warping to planet", throwable);
                return null;
            });
        }));
    }

    private void handleRemoteWarp(@NotNull Player sender, @NotNull String targetName, @NotNull String targetServer, @NotNull RemotePlanetData remotePlanetData) {
        if (!Boolean.TRUE.equals(remotePlanetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_HOME).getValue())) {
            sender.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                    Placeholder.parsed("player", targetName)
            ));
            SOUNDS.get("planet-warp-not-public").play(sender);
            return;
        }

        REMOTE_PLANET_MANAGER.warpToRemotePlanet(sender, targetServer, remotePlanetData.getPlanetId());
        notifyMembersAboutWarpUse(
                remotePlanetData.getMembersUUIDs(true),
                sender.getUniqueId()
        );
    }

    public static void notifyMembersAboutWarpUse(
            @NotNull Set<UUID> members,
            @NotNull UUID callerId
    ) {
        final String senderName = PLAYER_MANAGER.getPlayerNameByIdSafe(callerId);

        members.stream()
                .filter(uuid -> !uuid.equals(callerId))
                .map(Bukkit::getPlayer)
                .filter(onlineMember -> onlineMember != null && onlineMember.isOnline())
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_USE_NOTIFY_MEMBERS.get(),
                            Placeholder.parsed("player", senderName)
                    ));
                    SOUNDS.get("planet-warp-use-notify-members").play(onlineMember);
                });
    }

    public static boolean handlePlayerWarp(
            @NotNull Player bukkitPlayer,
            @NotNull PlanetInstance planet,
            @NotNull String targetName
    ) {
        final PlanetData planetData = planet.getPlanetData();

        // planet home is not public
        if (!Boolean.TRUE.equals(planetData.getSettings().getSetting(PlanetSettingImpl.PUBLIC_HOME).getValue())) {
            bukkitPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PLANET_WARP_NOT_PUBLIC.get(),
                    Placeholder.parsed("planet_owner", targetName)
            ));

            SOUNDS.get("planet-warp-not-public").play(bukkitPlayer);
            return false;
        }

        planet.warpPlayer(bukkitPlayer);
        bukkitPlayer.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_WARP_USE.get(),
                Placeholder.parsed("planet_owner", targetName)
        ));
        SOUNDS.get("planet-warp-use").play(bukkitPlayer);

        notifyMembersAboutWarpUse(planetData.getMembersUUIDs(true), bukkitPlayer.getUniqueId());
        return true;
    }
}
