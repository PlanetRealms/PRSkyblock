package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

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

import java.util.concurrent.CompletableFuture;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetVisitorKickEvent.class)
public class ForwardPlanetVisitorKickHandler implements RequestHandler<ForwardPlanetVisitorKickEvent, Boolean> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public CompletableFuture<Boolean> handle(ForwardPlanetVisitorKickEvent request) {
        final CompletableFuture<Boolean> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            final UUID visitorId = request.getKickedVisitorId();
            final UUID planetId = request.getPlanetId();
            try {
                final Player visitor = Bukkit.getPlayer(visitorId);
                final PlanetInstance planet = this.planetManager.get(planetId);
                if (visitor == null || planet == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_INSTANCE,
                            "Unable to kick visitor " + visitorId + " from planet " + planetId + ": visitor or planet not loaded"
                    );
                    result.complete(false);
                    return;
                }

                PlanetVisitorKickCmdExecutor.handleVisitorKick(
                        planet,
                        request.getPlayerId(),
                        visitor
                );
                result.complete(true);
            } catch (Exception error) {
                result.completeExceptionally(error);
            }
        }));
        return result;
    }
}
