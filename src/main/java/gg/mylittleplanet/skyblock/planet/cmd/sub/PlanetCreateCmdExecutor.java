package gg.mylittleplanet.skyblock.planet.cmd.sub;

import gg.mylittleplanet.commandapi.executors.CommandArguments;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.ForwardPlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.cooldown.PlayerActionCooldownManager;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetCreateCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final RemoteServerManager SERVER_MANAGER = INSTANCE.getRemoteServerManager();
    private static final ForwardPlanetManager FORWARD_MANAGER = INSTANCE.getForwardPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

    @Override
    public void execute(@NotNull Player sender, @NotNull CommandArguments args) {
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

            if (!INSTANCE.getServerType().isHostMode()) {
                final Optional<ProtocolServerData> server = SERVER_MANAGER.findHostModeServer(false);
                if (server.isEmpty()) {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_COMMANDS,
                            sender,
                            "Unable to find an available server for creating a planet."
                    );
                    return;
                }

                final MLPPlayer mlpPlayer = PLAYER_MANAGER.getFromCache(playerId);
                final String serverId = server.get().serverId();
                FORWARD_MANAGER.forwardPlanetCreate(playerId, serverId, template)
                        .thenAccept(remotePlanetData ->
                                REMOTE_PLANET_MANAGER.joinRemotePlanet(mlpPlayer, serverId, remotePlanetData.getPlanetId(), null)
                        );

                return;
            }

            final PlanetData newPlanetData = new PlanetData(playerId, template);

            // will create the world and the planet instance
            PLANET_MANAGER.createNewPlanetInstanceAsync(newPlanetData).thenAccept(planet -> {
                // something unexpected happened probably when creating the world
                if (planet == null) {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_COMMANDS,
                            sender,
                            "Error while creating new planet instance"
                    );
                    return;
                }

                sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_CREATION_SUCCESS.get()));
                SOUNDS.get("planet-creation-success").play(sender);

                planet.joinPlayer(sender, null);
            }).exceptionally(throwable -> {
                ErrorLog.unexpectedError(
                        DebugSourceImpl.PLANET_COMMANDS,
                        sender,
                        "Error while creating new planet instance",
                        throwable
                );
                return null;
            });
        }));
    }

    public static void createPlanet(@NotNull UUID planetId, @NotNull String template) {

    }


}
