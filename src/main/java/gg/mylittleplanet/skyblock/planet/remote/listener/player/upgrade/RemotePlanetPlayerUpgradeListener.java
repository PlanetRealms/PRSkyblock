package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeHandledEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPlayerUpgradeEvent.class)
public class RemotePlanetPlayerUpgradeListener implements EventSubscriber<RemotePlanetPlayerUpgradeEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final EventBus<RemoteEvent> localEventBus = INSTANCE.getLocalEventBus();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeEvent event) {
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
                        switch (upgrade) {
                            case SIZE -> planetInstance.upgradeIslandSizeAsync(playerId).thenAccept(upgradeResult ->
                                            this.callCallbackEvent(event, upgradeResult)
                                    )
                                    .exceptionally(ex -> {
                                        this.callCallbackEvent(event, false);
                                        return null;
                                    });
                            case BANK_LIMIT -> {
                                planetData.upgradeBankLimit();
                                this.callCallbackEvent(event, true);
                            }
                            case MEMBER_LIMIT -> {
                                planetData.upgradeMemberLimit();
                                this.callCallbackEvent(event, true);
                            }
                            case SPAWNER_TIME -> {
                                planetData.upgradeSpawnerTimeUpgrade();
                                this.callCallbackEvent(event, true);
                            }
                            case CROPS_GROWTH_SPEED -> {
                                planetData.upgradeCropsGrowthSpeed();
                                this.callCallbackEvent(event, true);
                            }
                            case GENERATOR_COOLDOWN -> {
                                planetData.upgradeGeneratorCooldown();
                                this.callCallbackEvent(event, true);
                            }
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
                event.getInstanceId(),
                upgrade,
                upgradeResult
        );
        localEventBus.post(remoteEvent);
        remoteEventBus.post(remoteEvent);
    }
}