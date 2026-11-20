package com.planetrealms.skyblock.planet.region.hud;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanetRegionHudStateTest {
    @Test
    void rotationAdvancesEveryFourSecondsAndWrapsAround() {
        assertEquals(0, PlanetRegionHudState.rotationIndex(0, 3));
        assertEquals(0, PlanetRegionHudState.rotationIndex(3_999, 3));
        assertEquals(1, PlanetRegionHudState.rotationIndex(4_000, 3));
        assertEquals(2, PlanetRegionHudState.rotationIndex(11_999, 3));
        assertEquals(0, PlanetRegionHudState.rotationIndex(12_000, 3));
        assertEquals(0, PlanetRegionHudState.rotationIndex(-1_000, 3));
    }

    @Test
    void indicatorUsesDotsForSmallListsAndNumbersForLargerLists() {
        assertEquals("1/1", PlanetRegionHudState.indicator(0, 1));
        assertEquals("● ○ ○  1/3", PlanetRegionHudState.indicator(0, 3));
        assertEquals("○ ● ○  2/3", PlanetRegionHudState.indicator(1, 3));
        assertEquals("3/7", PlanetRegionHudState.indicator(2, 7));
    }

    @Test
    void entryOverridesAndRestoresTrackedObjective() {
        final UUID playerId = UUID.randomUUID();
        final UUID planetId = UUID.randomUUID();

        try {
            PlanetRegionHudState.updateTracked(playerId, List.of("region:DAILY:0"), List.of("Meadow Daily 20%"));
            assertEquals("Meadow Daily 20%", PlanetRegionHudState.currentTrackedLine(playerId));
            assertEquals("1/1", PlanetRegionHudState.trackingIndicator(playerId));
            assertEquals("Meadow Daily 20%", PlanetRegionHudState.trackedLine(playerId, 1));

            PlanetRegionHudState.showEntry(playerId, planetId, "meadow", "Entering Meadow");
            assertEquals("Entering Meadow", PlanetRegionHudState.entryLine(playerId));
            assertEquals("", PlanetRegionHudState.currentTrackedLine(playerId));
            assertEquals("", PlanetRegionHudState.trackingIndicator(playerId));

            PlanetRegionHudState.clearEntry(playerId);
            assertEquals("", PlanetRegionHudState.entryLine(playerId));
            assertEquals("Meadow Daily 20%", PlanetRegionHudState.currentTrackedLine(playerId));
        } finally {
            PlanetRegionHudState.clear(playerId);
        }

        assertEquals("", PlanetRegionHudState.currentTrackedLine(playerId));
        assertEquals("", PlanetRegionHudState.trackingIndicator(playerId));
    }

    @Test
    void changingProgressDoesNotResetTheCarousel() {
        final UUID playerId = UUID.randomUUID();
        try {
            PlanetRegionHudState.updateTracked(playerId, List.of("a", "b"), List.of("A 10%", "B 0%"));
            PlanetRegionHudState.updateTracked(playerId, List.of("a", "b"), List.of("A 15%", "B 0%"));
            assertEquals("A 15%", PlanetRegionHudState.currentTrackedLine(playerId));
        } finally {
            PlanetRegionHudState.clear(playerId);
        }
    }
}
