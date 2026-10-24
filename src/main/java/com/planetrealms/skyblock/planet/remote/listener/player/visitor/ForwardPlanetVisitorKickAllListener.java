package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.visitor.PlanetVisitorKickAllCmdExecutor;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.visitor.ForwardPlanetVisitorKickAllEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetVisitorKickAllEvent.class)
public class ForwardPlanetVisitorKickAllListener implements PlanetEventSubscriber<ForwardPlanetVisitorKickAllEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetVisitorKickAllEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not kick all visitors from planet " + planetId + " because planet instance is null in cache"
            );
            return;
        }

        PlanetVisitorKickAllCmdExecutor.handleKickAll(
                planetInstance,
                playerId
        );
    }
}