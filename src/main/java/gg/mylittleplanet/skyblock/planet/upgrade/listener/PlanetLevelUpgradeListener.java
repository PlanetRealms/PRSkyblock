package gg.mylittleplanet.skyblock.planet.upgrade.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.event.PlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyAllOnlineMembers;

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

                this.notifyMembersAboutPlanetLevelThreshold(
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

    private void notifyMembersAboutPlanetLevelThreshold(
            @NotNull Set<@NotNull UUID> members,
            @NotNull PlanetLevelRequirement requirement,
            float threshold
    ) {
        final Component msg = ColorUtils.color(
                requirement.thresholdMessage(),
                Placeholder.parsed("threshold", (int) threshold + "")
        );
        final String sound = "planet-level-threshold-reached";

        notifyAllOnlineMembers(
                members,
                null,
                msg,
                INSTANCE.getSounds().get(sound)
        );
    }
}
