package gg.mylittleplanet.skyblock.planet.upgrade.listener;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.event.PlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.level.RemotePlanetLevelThresholdReachedEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.notifyMembersAboutPlanetLevelThreshold;

@MLPListener
public class PlanetLevelUpgradeListener implements Listener {

    @EventHandler
    public void onUpdate(PlanetDataUpdateEvent event) {
        final PlanetData planetData = event.getPlanetData();

        final PlanetUpgrades upgrades = planetData.getUpgrades();
        final PlanetLevelUpgrade levelUpgrade = upgrades.getNextUpgradeInstance(PlanetUpgrade.LEVEL);
        if (levelUpgrade == null) return;

        for (int index : levelUpgrade.progressRequirements()) {
            final PlanetLevelRequirement requirement = levelUpgrade.requirements().get(index - 1);
            final float lastProgress = upgrades.getLastLevelProgress().computeIfAbsent(index, k -> 0.0f);

            final float progress = RequirementUtils.getRequirementsProgress(List.of(requirement.requirement()),
                    new RemotePlanetRequirementContext(RemotePlanetData.of(planetData))
            );
            final float percentage = (progress * 100);

            for (float progressInterval : levelUpgrade.progressIntervals()) {
                if (lastProgress >= progressInterval || percentage < progressInterval) continue;

                final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();

                eventBus.post(new RemotePlanetLevelThresholdReachedEvent(
                        planetData.getPlanetId(),
                        index,
                        progressInterval
                ));

                notifyMembersAboutPlanetLevelThreshold(
                        planetData.getMembersUUIDs(true),
                        requirement,
                        progressInterval
                );
                break;
            }

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_DATA,
                    String.format(
                            "Planet %s level upgrade progress for requirement index %d: %.2f%%",
                            planetData.getPlanetId(),
                            index,
                            percentage
                    )
            );
            upgrades.getLastLevelProgress().put(index, percentage);
        }
    }
}
