package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetBankBalanceRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.points.RemotePlanetPointsRequirement;
import net.kyori.adventure.text.Component;
import org.junit.jupiter.api.Test;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@NotNullByDefault
class PlanetRegionUnlockRequirementsTest {

    @Test
    void unlockCostsComeFromTheSameRequirementsShownToPlayers() {
        final var region = region(List.of(
                requirement(new RemotePlanetRegionUnlockPointsRequirement("", "", List.of(), 2)),
                requirement(new RemotePlanetBankBalanceRequirement("", "", List.of(), 100L)),
                requirement(new RemotePlanetPointsRequirement("", "", List.of(), 300))
        ));

        assertEquals(new PlanetRegionUnlockRequirements.Costs(2, 100L),
                PlanetRegionUnlockRequirements.costs(region));
    }

    @Test
    void nonSpendableRequirementsDoNotChargeResources() {
        final var region = region(List.of(
                requirement(new RemotePlanetPointsRequirement("", "", List.of(), 300))
        ));

        assertEquals(new PlanetRegionUnlockRequirements.Costs(0, 0L),
                PlanetRegionUnlockRequirements.costs(region));
    }

    @Test
    void duplicateSpendableRequirementsAreRejectedByRegionConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> region(List.of(
                requirement(new RemotePlanetRegionUnlockPointsRequirement("", "", List.of(), 1)),
                requirement(new RemotePlanetRegionUnlockPointsRequirement("", "", List.of(), 2))
        )));
    }

    private static PlanetRegionRequirement requirement(
            RemotePlanetRequirement<?> requirement
    ) {
        return new PlanetRegionRequirement(requirement, List.of());
    }

    private static PlanetRegionConfig region(List<PlanetRegionRequirement> unlockRequirements) {
        return new PlanetRegionConfig(
                "test", Component.text("Test"), "test",
                PlanetBorder.fromCells(Set.of(PlanetBorder.key(0, 0))),
                "", "", "", Set.of(),
                unlockRequirements, List.of(), List.of(), List.of(), new float[0],
                List.of(), List.of(), Set.of(), Set.of(), Set.of()
        );
    }
}
