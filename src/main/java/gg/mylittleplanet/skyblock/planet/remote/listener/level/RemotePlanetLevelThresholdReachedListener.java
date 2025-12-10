package gg.mylittleplanet.skyblock.planet.remote.listener.level;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.level.RemotePlanetLevelThresholdReachedEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.points.RemotePlanetPointsModifyEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.notifyMembersAboutPlanetLevelThreshold;

@MLPRemoteListener(RemotePlanetPointsModifyEvent.class)
public class RemotePlanetLevelThresholdReachedListener implements EventSubscriber<RemotePlanetLevelThresholdReachedEvent> {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    @Override
    public void onEvent(@NotNull RemotePlanetLevelThresholdReachedEvent event) {
        final UUID planetId = event.getPlanetId();
        final RemotePlanetData planetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
        if (planetData == null) return;

        final PlanetUpgrades upgrades = planetData.getUpgrades();
        final PlanetLevelUpgrade levelUpgrade = upgrades.getNextUpgradeInstance(PlanetUpgrade.LEVEL);

        notifyMembersAboutPlanetLevelThreshold(
                planetData.getMembersUUIDs(true),
                levelUpgrade.requirements().get(event.getRequirementIndex()),
                event.getRequirementThreshold()
        );
    }
}
