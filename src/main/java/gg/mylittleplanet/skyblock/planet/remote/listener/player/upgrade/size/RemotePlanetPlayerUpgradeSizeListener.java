package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.size;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size.RemotePlanetPlayerUpgradeSizeEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.size.RemotePlanetPlayerUpgradeSizeHandledEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(eventType = RemotePlanetPlayerUpgradeSizeEvent.class)
public class RemotePlanetPlayerUpgradeSizeListener implements EventSubscriber<RemotePlanetPlayerUpgradeSizeEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeSizeEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        if (!event.getRemoteServer().equals(INSTANCE.getServerId()))
            return;

        planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planetInstance ->
            planetInstance.upgradeIslandSizeAsync(playerId).thenAccept(upgradeResult ->
                    remoteEventBus.post(new RemotePlanetPlayerUpgradeSizeHandledEvent(
                            planetId,
                            playerId,
                            event.getInstanceId(),
                            upgradeResult
                    ))
            )
        );
    }
}