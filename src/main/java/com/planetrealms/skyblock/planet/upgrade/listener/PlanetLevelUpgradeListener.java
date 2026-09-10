package com.planetrealms.skyblock.planet.upgrade.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrades;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

@PRListener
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
                    DebugSourceImpl.PLANET_LEVEL,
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
