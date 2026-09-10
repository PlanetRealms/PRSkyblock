package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.visitor.PlanetVisitorUnBanCmdExecutor;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorUnBanEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetVisitorUnBanEvent.class)
public class RemotePlanetVisitorUnBanListener implements PlanetEventSubscriber<RemotePlanetVisitorUnBanEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorUnBanEvent event) {
        final UUID planetId = event.getPlanetId();
        final UUID visitorId = event.getUnbannedVisitorId();
        final UUID senderId = event.getPlayerId();

        final PlanetInstance planetInstance = planetManager.get(planetId);
        if (planetInstance == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Could not unban visitor %s from planet %s because the planet instance is null".formatted(
                            visitorId,
                            planetId
                    )
            );
            return;
        }

        PlanetVisitorUnBanCmdExecutor.handleVisitorUnBan(planetInstance, senderId, visitorId);
    }
}