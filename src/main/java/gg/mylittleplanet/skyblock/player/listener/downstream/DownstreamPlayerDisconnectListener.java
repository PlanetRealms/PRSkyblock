package gg.mylittleplanet.skyblock.player.listener.downstream;

import gg.mylittleplanet.protocol.event.ProtocolEventSubscriber;
import gg.mylittleplanet.protocol.event.player.connection.DownstreamPlayerDisconnectEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(DownstreamPlayerDisconnectEvent.class)
public class DownstreamPlayerDisconnectListener implements ProtocolEventSubscriber<DownstreamPlayerDisconnectEvent> {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @Override
    public void onEventInternal(@NotNull DownstreamPlayerDisconnectEvent event) {
        final UUID playerId = event.getPlayerId();
        this.playerManager.removeFromNetwork(playerId);

        System.out.println("Disconnecting player");
        final UUID planetId = this.playerManager.getPlanetIdForPlayer(playerId);
        final PlanetInstance planetInstance = this.planetManager.get(planetId);
        if (planetInstance != null) {
            planetInstance.removeOnlineMember(playerId);
        }
    }
}
