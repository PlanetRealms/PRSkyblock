package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.generator;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.generator.RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterGeneratorCooldownReductionUpgrade;

@MLPRemoteListener(RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent.class)
public class RemotePlanetPlayerUpgradeGeneratorCooldownReductionListener implements EventSubscriber<RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeGeneratorCooldownReductionEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        if (event.getRemoteServer().equals(INSTANCE.getServerId())) {
            planetManager.resolveLocalPlanetInstanceAsync(null, planetId).thenAccept(planetInstance -> {
                final PlanetData planetData = planetInstance.getPlanetData();
                planetData.upgradeGeneratorCooldownReduction();
                runMemberActionsAfterGeneratorCooldownReductionUpgrade(playerId, RemotePlanetData.of(planetData));
            });
            return;
        }

        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
        runMemberActionsAfterGeneratorCooldownReductionUpgrade(playerId, remotePlanetData);
    }
}
