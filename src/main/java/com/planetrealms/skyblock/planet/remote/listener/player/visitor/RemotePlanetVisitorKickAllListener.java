package com.planetrealms.skyblock.planet.remote.listener.player.visitor;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.cmd.sub.visitor.PlanetVisitorKickAllCmdExecutor;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.visitor.RemotePlanetVisitorKickAllEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetVisitorKickAllEvent.class)
public class RemotePlanetVisitorKickAllListener implements PlanetEventSubscriber<RemotePlanetVisitorKickAllEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetVisitorKickAllEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        final PlanetInstance planetInstance = planetManager.get(planetId);

        PlanetVisitorKickAllCmdExecutor.handleKickAll(
                planetInstance,
                playerId
        );
    }
}