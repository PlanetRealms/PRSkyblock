package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNullByDefault;

/**
 * Unlock eligibility is determined by normal planet requirements.
 * Only resource requirements also debit a balance on successful unlock.
 */
@UtilityClass
@NotNullByDefault
public class PlanetRegionUnlockRequirements {

    public static boolean areMet(PlanetRegionConfig region, RemotePlanetData data) {
        final var context = new RemotePlanetRequirementContext(data);
        for (final PlanetRegionRequirement entry : region.unlockRequirements())
            if (!entry.requirement().isMet(context))
                return false;
        return true;
    }

    public static Costs costs(PlanetRegionConfig region) {
        int points = 0;
        long bank = 0;
        for (final PlanetRegionRequirement entry : region.unlockRequirements()) {
            switch (entry.requirement()) {
                case RemotePlanetRegionUnlockPointsRequirement required -> points += required.getAmount();
                case RemotePlanetBankBalanceRequirement required -> bank += required.getBalance();
                default -> {
                    // Other requirements only gate the unlock; they are not spent.
                }
            }
        }
        return new Costs(points, bank);
    }

    public record Costs(int points, long bank) {
    }
}
