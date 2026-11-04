package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.visitor.PlanetVisitorKickCmdExecutor;
import com.planetrealms.skyblock.planet.remote.event.player.visitor.ForwardPlanetVisitorKickEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetVisitorKickEvent.class)
public class ForwardPlanetVisitorKickHandler implements RequestHandler<ForwardPlanetVisitorKickEvent, Boolean> {

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetVisitorKickEvent request) {
        try {
            this.execute(request);
            return CompletableFuture.completedFuture(true);
        } catch (Exception error) {
            return CompletableFuture.failedFuture(error);
        }
    }

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    private void execute(@NotNull ForwardPlanetVisitorKickEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getKickedVisitorId();

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player visitorPlayer = Bukkit.getPlayer(visitorId);
            final PlanetInstance planetInstance = planetManager.get(planetId);
            if (visitorPlayer == null || planetInstance == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_INSTANCE,
                        "Kicking visitor from local planet but visitor or planet is null: visitorId=%s, planetId=%s, kickerId=%s".formatted(
                                visitorId,
                                planetId,
                                playerId
                        )
                );
                return;
            }
            PlanetVisitorKickCmdExecutor.handleVisitorKick(
                    planetInstance,
                    playerId,
                    visitorPlayer
            );
        }));
    }
}
