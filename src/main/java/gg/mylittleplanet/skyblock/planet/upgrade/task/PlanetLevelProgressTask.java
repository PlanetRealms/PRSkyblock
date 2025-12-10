package gg.mylittleplanet.skyblock.planet.upgrade.task;

import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.level.RemotePlanetLevelThresholdReachedEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.notifyMembersAboutPlanetLevelThreshold;

public class PlanetLevelProgressTask extends AbstractTask {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PlanetUpgrade levelUpgrade = PlanetUpgrade.LEVEL;

    public PlanetLevelProgressTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .timeUnit(CustomTimeUnit.SECONDS)
                .interval(3L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        for (PlanetData planetData : this.planetDataManager.getValues()) {
            final PlanetUpgrades upgrades = planetData.getUpgrades();
            final PlanetLevelUpgrade levelUpgrade = upgrades.getNextUpgradeInstance(this.levelUpgrade);
            if (levelUpgrade == null) continue;

            for (int index : levelUpgrade.progressRequirements()) {
                final PlanetLevelRequirement requirement = levelUpgrade.requirements().get(index);
                final float lastProgress = upgrades.getLastLevelProgress().computeIfAbsent(index, k -> 0.0f);

                final float progress = RequirementUtils.getRequirementsProgress(List.of(requirement.requirement()),
                        new RemotePlanetRequirementContext(RemotePlanetData.of(planetData))
                );
                final float percentage = (progress * 100);

                for (float progressInterval : levelUpgrade.progressIntervals()) {
                    if (lastProgress < progressInterval && percentage >= progressInterval) {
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
                }

                upgrades.getLastLevelProgress().put(index, percentage);
            }
        }
    }
}
