package com.planetrealms.skyblock.planet.cmd.sub;

import com.planetrealms.commandapi.executors.CommandArguments;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.executor.PlanetCommandExecutor;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.ForwardPlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.cooldown.PlayerActionCooldownManager;
import com.planetrealms.skyblock.server.remote.RemoteServerManager;
import com.planetrealms.skyblock.utils.ErrorLog;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PlanetCreateCmdExecutor extends PlanetCommandExecutor {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();
    private static final PlanetDataManager PLANET_DATA_MANAGER = INSTANCE.getPlanetDataManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private static final TaskScheduler TASK_SCHEDULER = INSTANCE.getTaskScheduler();
    private static final PlayerActionCooldownManager COOLDOWN_MANAGER = INSTANCE.getPlayerActionCooldownManager();
    private static final RemoteServerManager SERVER_MANAGER = INSTANCE.getRemoteServerManager();
    private static final ForwardPlanetManager FORWARD_MANAGER = INSTANCE.getForwardPlanetManager();
    private static final RemotePlanetManager REMOTE_PLANET_MANAGER = INSTANCE.getRemotePlanetManager();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();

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
                sender.sendMessage(ColorUtils.color(PRMessages.PLANET_ALREADY_EXISTS.get()));
                SOUNDS.get("planet-already-exists").play(sender);
                return;
            }

            if (!INSTANCE.getServerType().isHostMode()) {
                final Optional<ProtocolServerData> server = SERVER_MANAGER.findHostModeServer(false);
                if (server.isEmpty()) {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.SERVER_CONNECTION,
                            sender,
                            "Unable to find an available server for creating a planet."
                    );
                    return;
                }

                final PRPlayer prPlayer = PLAYER_MANAGER.getFromCache(playerId);
                final String serverId = server.get().serverId();
                FORWARD_MANAGER.forwardPlanetCreate(playerId, serverId, template)
                        .thenAccept(remotePlanetData ->
                                REMOTE_PLANET_MANAGER.joinRemotePlanet(prPlayer, serverId, remotePlanetData.getPlanetId(), null)
                        );

                return;
            }

            final PlanetData newPlanetData = new PlanetData(playerId, template);

            // will create the world and the planet instance
            PLANET_MANAGER.createNewPlanetInstanceAsync(newPlanetData).thenAccept(planet -> {
                // something unexpected happened probably when creating the world
                if (planet == null) {
                    ErrorLog.unexpectedError(
                            DebugSourceImpl.PLANET_INSTANCE,
                            sender,
                            "Error while creating new planet instance"
                    );
                    return;
                }

                sender.sendMessage(ColorUtils.color(PRMessages.PLANET_CREATION_SUCCESS.get()));
                SOUNDS.get("planet-creation-success").play(sender);

                planet.joinPlayer(sender, null);
            }).exceptionally(throwable -> {
                ErrorLog.unexpectedError(
                        DebugSourceImpl.PLANET_INSTANCE,
                        sender,
                        "Error while creating new planet instance",
                        throwable
                );
                return null;
            });
        }));
    }
}
