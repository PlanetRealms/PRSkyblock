package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commandapi.executors.PlayerCommandExecutor;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.ForwardRemotePlanetCreateManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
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

public class PlanetCreateCmdExecutor implements PlayerCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final RemoteServerManager SERVER_MANAGER = INSTANCE.getRemoteServerManager();
    private static final ForwardRemotePlanetCreateManager CREATE_MANAGER = INSTANCE.getForwardRemotePlanetCreateManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();


    @Override
    public void run(Player sender, CommandArguments args)  {
        final String template = args.getUnchecked(0);
        assert template != null;

        final UUID playerId = sender.getUniqueId();

        if (!COOLDOWN_MANAGER.addAndHandleActionCooldown(sender, "planet-create", 2500))
            return;

        TASK_SCHEDULER.schedule(Tasks.async(INSTANCE, ctx -> {
            // technically might fetch it from the db, but it's needed to know if the player already has a planet
            final PlanetData currentPlanetData = PLANET_DATA_MANAGER.get(playerId, false);
            if (currentPlanetData != null) {
                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_ALREADY_EXISTS.get()));
                SOUNDS.get("planet-already-exists").play(sender);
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
                CREATE_MANAGER.forwardPlanetCreate(serverId, playerId, template)
                        .thenAccept(remotePlanetData ->
                                REMOTE_PLANET_MANAGER.joinRemotePlanet(sender, serverId, remotePlanetData.getPlanetId(), null)
                        );

                return;
            }

            final PlanetData newPlanetData = new PlanetData(sender.getUniqueId(), template);

            // will create the world and the planet instance
            PLANET_MANAGER.createNewPlanetInstanceAsync(newPlanetData).thenAccept(planet -> {
                // something unexpected happened probably when creating the world
                if (planet == null) {
                    ErrorLog.unexpectedError(sender, "Error while creating new planet instance");
                    return;
                }

                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.get()));
                SOUNDS.get("planet-creation-success").play(sender);

                planet.joinPlayer(sender, null);
            }).exceptionally(throwable -> {
                ErrorLog.unexpectedError(sender, "Error while creating new planet instance", throwable);
                return null;
            });
        }));
    }
}
