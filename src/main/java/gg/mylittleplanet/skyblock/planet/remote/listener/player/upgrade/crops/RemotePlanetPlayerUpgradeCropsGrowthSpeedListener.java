package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.crops;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.crops.RemotePlanetPlayerUpgradeCropsGrowthSpeedEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterCropsGrowthSpeedUpgrade;

@MLPRemoteListener(eventType = RemotePlanetPlayerUpgradeCropsGrowthSpeedEvent.class)
public class RemotePlanetPlayerUpgradeCropsGrowthSpeedListener implements EventSubscriber<RemotePlanetPlayerUpgradeCropsGrowthSpeedEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeCropsGrowthSpeedEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        if (event.getRemoteServer().equals(INSTANCE.getServerId())) {
            planetManager.resolveLocalPlanetInstanceAsync(planetId).thenAccept(planetInstance -> {
                final PlanetData planetData = planetInstance.getPlanetData();
                planetData.upgradeCropsGrowthSpeed();
                runMemberActionsAfterCropsGrowthSpeedUpgrade(playerId, RemotePlanetData.of(planetData));
            });
            return;
        }

        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
        runMemberActionsAfterCropsGrowthSpeedUpgrade(playerId, remotePlanetData);
    }
}