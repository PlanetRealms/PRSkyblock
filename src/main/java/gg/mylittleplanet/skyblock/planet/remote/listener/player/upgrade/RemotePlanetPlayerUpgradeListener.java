package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade;

import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.event.impl.rabbitmq.RabbitEvent;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeHandledEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME why is this not posted to the target server only?
//  Maybe there used to be member notify? If so why was it removed?
//  figure out and fix (at the least post to target server only for sure)
@MLPRemoteListener(RemotePlanetPlayerUpgradeEvent.class)
public class RemotePlanetPlayerUpgradeListener implements PlanetEventSubscriber<RemotePlanetPlayerUpgradeEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final EventBus<RabbitEvent> localEventBus = INSTANCE.getLocalEventBus();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerUpgradeEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetUpgrade upgrade = event.getPlanetUpgrade();

        if (event.getRemoteServer().equals(INSTANCE.getServerId())) {
            planetManager.resolveLocalPlanetInstanceAsync(null, planetId).thenAccept(planetInstance -> {
                        if (planetInstance == null) {
                            this.callCallbackEvent(event, false);
                            return;
                        }
                        final PlanetData planetData = planetInstance.getPlanetData();

                        if (upgrade == PlanetUpgrade.LEVEL) {
                            planetInstance.upgradeIslandSizeAsync(playerId).thenAccept(upgradeResult ->
                                            this.callCallbackEvent(event, upgradeResult)
                                    )
                                    .exceptionally(ex -> {
                                        this.callCallbackEvent(event, false);
                                        return null;
                                    });
                        } else {
                            final boolean result = planetData.getUpgrades().upgrade(upgrade);
                            this.callCallbackEvent(event, result);
                        }
                    }
            );
        }
    }

    private void callCallbackEvent(RemotePlanetPlayerUpgradeEvent event, boolean upgradeResult) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetUpgrade upgrade = event.getPlanetUpgrade();

        final var remoteEvent = new RemotePlanetPlayerUpgradeHandledEvent(
                planetId,
                playerId,
                event.getOriginServerId(),
                upgrade,
                upgradeResult
        );
        localEventBus.post(remoteEvent);
        remoteEventBus.post(remoteEvent);
    }
}