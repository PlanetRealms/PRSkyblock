package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.generator;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.generator.RemotePlanetPlayerUpgradeGeneratorCooldownEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterGeneratorCooldownUpgrade;

@MLPRemoteListener(RemotePlanetPlayerUpgradeGeneratorCooldownEvent.class)
public class RemotePlanetPlayerUpgradeGeneratorCooldownListener implements EventSubscriber<RemotePlanetPlayerUpgradeGeneratorCooldownEvent> {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetPlayerUpgradeGeneratorCooldownEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();

        if (event.getRemoteServer().equals(INSTANCE.getServerId())) {
            planetManager.resolveLocalPlanetInstanceAsync(null, planetId).thenAccept(planetInstance -> {
                final PlanetData planetData = planetInstance.getPlanetData();
                planetData.upgradeGeneratorCooldown();
                runMemberActionsAfterGeneratorCooldownUpgrade(playerId, RemotePlanetData.of(planetData));
            });
            return;
        }

        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(event.getInstanceId(), planetId);
        runMemberActionsAfterGeneratorCooldownUpgrade(playerId, remotePlanetData);
    }
}
