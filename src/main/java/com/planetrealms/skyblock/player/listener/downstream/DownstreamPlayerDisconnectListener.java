package com.planetrealms.skyblock.player.listener.downstream;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.event.ProtocolEventSubscriber;
import com.planetrealms.protocol.event.player.connection.DownstreamPlayerDisconnectEvent;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(DownstreamPlayerDisconnectEvent.class)
public class DownstreamPlayerDisconnectListener implements ProtocolEventSubscriber<DownstreamPlayerDisconnectEvent> {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerDisconnectEvent event) {
        final UUID playerId = event.getPlayerId();
        this.playerManager.removeFromNetwork(playerId);

        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final PlanetInstance planetInstance = this.planetManager.get(planetId);
        if (planetInstance != null) {
            planetInstance.removeOnlineMember(playerId);
        }
    }
}
