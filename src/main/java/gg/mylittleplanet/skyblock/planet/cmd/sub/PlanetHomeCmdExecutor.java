package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;

import java.util.Optional;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetHomeCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final RemoteServerManager SERVER_MANAGER = INSTANCE.getRemoteServerManager();
    private static final ForwardPlanetManager FORWARD_REMOTE_PLANET_MANAGER = INSTANCE.getForwardPlanetManager();

    @Override
    public void run(Player sender, CommandArguments args)  {
        final UUID playerId = sender.getUniqueId();

        if (COOLDOWN_MANAGER.handleActionCooldown(sender, "planet-not-created-home"))
            return;

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-home", 1000))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            final UUID planetId = PLAYER_MANAGER.getPlanetIdForPlayer(playerId);

            final String targetServer = REMOTE_PLANET_MANAGER.getServerByPlanetId(planetId);
            if (targetServer != null) {
                System.out.println("Remote planet join!");
                REMOTE_PLANET_MANAGER.joinRemotePlanet(sender, targetServer, planetId, null);
                return;
            }

            if (!MLPConfig.CAN_HOST_PLANETS.get()) {
                final Optional<RemoteServerData> server = SERVER_MANAGER.findHostModeServer(false);
                if (server.isEmpty()) {
                    sender.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
                    ErrorLog.unexpectedError("Unable to find an available server for creating a planet.");
                    return;
                }

                final String serverId = server.get().serverId();
                FORWARD_REMOTE_PLANET_MANAGER.forwardPlanetLoad(serverId, planetId)
                        .thenAccept(remotePlanetData ->
                                REMOTE_PLANET_MANAGER.joinRemotePlanet(sender, serverId, planetId, null)
                        );
                return;
            }

            // if the planet is not loaded on a remote server we get it from here if it's present
            // or we just load it from the database here
            PLANET_MANAGER.resolveLocalPlanetInstanceAsync(sender, planetId).thenAccept(planet -> {
                if (planet == null) {
                    COOLDOWN_MANAGER.addActionCooldown(sender, "planet-not-created-home", 3000);
                    return;
                }

                planet.joinPlayer(sender, null);
            }).exceptionally(throwable -> {
                ErrorLog.unexpectedError(sender, "Error while joining planet home", throwable);
                return null;
            });
        }));
    }
}
