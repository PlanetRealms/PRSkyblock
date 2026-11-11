package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Conditions and costs of opening a region. These are separate from
 * progression objectives that award the next unlock point.
 */
@UtilityClass
@NotNullByDefault
public class PlanetRegionUnlockRequirements {

    public static int pointsCost(PlanetRegionConfig region) {
        for (final PlanetRegionRequirement entry : region.unlockRequirements())
            if (entry.requirement() instanceof RemotePlanetRegionUnlockPointsRequirement points)
                return points.getAmount();
        return 0;
    }

    public static long bankCost(PlanetRegionConfig region) {
        for (final PlanetRegionRequirement entry : region.unlockRequirements())
            if (entry.requirement() instanceof RemotePlanetBankBalanceRequirement balance)
                return balance.getBalance();
        return 0;
    }

    public static boolean areMet(PlanetRegionConfig region, RemotePlanetData data) {
        final var context = new RemotePlanetRequirementContext(data);
        for (final PlanetRegionRequirement entry : region.unlockRequirements()) {
            switch (entry.requirement()) {
                case RemotePlanetRegionUnlockPointsRequirement points -> {
                    if (!points.isMet(context)) return false;
                }
                case RemotePlanetBankBalanceRequirement balance -> {
                    if (!balance.isMet(context)) return false;
                }
                default -> {
                    return false;
                }
            }
        }
        return true;
    }

    public static boolean hasPoints(PlanetRegionConfig region, RemotePlanetData data) {
        return data.getRegionUnlockPoints() >= pointsCost(region);
    }

    public static boolean canAfford(PlanetRegionConfig region, int points, long bankBalance) {
        return points >= pointsCost(region) && bankBalance >= bankCost(region);
    }
}
