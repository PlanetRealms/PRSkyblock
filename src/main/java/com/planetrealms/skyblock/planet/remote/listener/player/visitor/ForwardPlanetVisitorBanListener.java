package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.visitor.PlanetVisitorBanCmdExecutor;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.visitor.ForwardPlanetVisitorBanEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(ForwardPlanetVisitorBanEvent.class)
public class ForwardPlanetVisitorBanListener implements PlanetEventSubscriber<ForwardPlanetVisitorBanEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull ForwardPlanetVisitorBanEvent event) {
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getBannedVisitorId();
        final UUID senderId = event.getPlayerId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Could not ban visitor %s from planet %s because the planet instance is null".formatted(
                            visitorId,
                            planetId
                    )
            );
            return;
        }

        PlanetVisitorBanCmdExecutor.handleVisitorBan(planetInstance, senderId, visitorId);
    }
}