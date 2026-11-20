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
        assertEquals("1/3", PlanetRegionHudState.indicator(0, 3));
        assertEquals("2/3", PlanetRegionHudState.indicator(1, 3));
        assertEquals("3/7", PlanetRegionHudState.indicator(2, 7));
    }

    @Test
    void entryOverridesAndRestoresTrackedObjective() {
        final UUID playerId = UUID.randomUUID();
        final UUID planetId = UUID.randomUUID();

        try {
            PlanetRegionHudState.updateTracked(playerId, List.of(new PlanetRegionHudState.Task("region:DAILY:0", "Meadow Daily 20%", "MEADOW • DAILY", "Break 10 blocks today", "2 / 10", 20)));
            assertEquals("Meadow Daily 20%", PlanetRegionHudState.currentTrackedLine(playerId));
            assertEquals("1/1", PlanetRegionHudState.trackingIndicator(playerId));
            assertEquals("MEADOW • DAILY", PlanetRegionHudState.trackingTitle(playerId));
            assertEquals("Break 10 blocks today", PlanetRegionHudState.trackingDescription(playerId));
            assertEquals("2 / 10", PlanetRegionHudState.trackingAmount(playerId));
            assertEquals("20%", PlanetRegionHudState.trackingPercent(playerId));
            assertEquals("20", PlanetRegionHudState.trackingProgress(playerId));
            assertEquals("1", PlanetRegionHudState.trackingVisible(playerId));
            assertEquals("Meadow Daily 20%", PlanetRegionHudState.trackedLine(playerId, 1));

            PlanetRegionHudState.showEntry(playerId, planetId, "meadow", "Entering Meadow");
            assertEquals("Entering Meadow", PlanetRegionHudState.entryLine(playerId));
            assertEquals("", PlanetRegionHudState.currentTrackedLine(playerId));
            assertEquals("", PlanetRegionHudState.trackingIndicator(playerId));
            assertEquals("0", PlanetRegionHudState.trackingVisible(playerId));
            assertEquals("1", PlanetRegionHudState.entryVisible(playerId));
            assertEquals("1", PlanetRegionHudState.hudVisible(playerId));

            PlanetRegionHudState.clearEntry(playerId);
            assertEquals("", PlanetRegionHudState.entryLine(playerId));
            assertEquals("Meadow Daily 20%", PlanetRegionHudState.currentTrackedLine(playerId));
        } finally {
            PlanetRegionHudState.clear(playerId);
        }

        assertEquals("", PlanetRegionHudState.currentTrackedLine(playerId));
        assertEquals("", PlanetRegionHudState.trackingIndicator(playerId));
        assertEquals("0", PlanetRegionHudState.hudVisible(playerId));
    }

    @Test
    void compactRowsShowThreeTasksAndHideDuringEntry() {
        final UUID id = UUID.randomUUID();
        final UUID planetId = UUID.randomUUID();
        try {
            PlanetRegionHudState.updateTracked(id, List.of(
                    new PlanetRegionHudState.Task("1", "", "", "Break 10 blocks", "4 / 10", 40),
                    new PlanetRegionHudState.Task("2", "", "", "Kill 20 zombies", "8 / 20", 40),
                    new PlanetRegionHudState.Task("3", "", "", "Earn 500 points", "240 / 500", 48)
            ));

            assertEquals("Break 10 blocks [4/10]", PlanetRegionHudState.trackingRow(id, 1));
            assertEquals("Kill 20 zombies [8/20]", PlanetRegionHudState.trackingRow(id, 2));
            assertEquals("Earn 500 points [240/500]", PlanetRegionHudState.trackingRow(id, 3));
            assertEquals("1", PlanetRegionHudState.trackingRowVisible(id, 3));
            assertEquals("", PlanetRegionHudState.trackingRow(id, 4));
            assertEquals("0", PlanetRegionHudState.trackingRowVisible(id, 4));

            PlanetRegionHudState.showEntry(id, planetId, "swamp", "Entering Swamp");
            assertEquals("", PlanetRegionHudState.trackingRow(id, 1));
            assertEquals("0", PlanetRegionHudState.trackingRowVisible(id, 1));
            PlanetRegionHudState.clearEntry(id);
            assertEquals("Break 10 blocks [4/10]", PlanetRegionHudState.trackingRow(id, 1));
        } finally {
            PlanetRegionHudState.clear(id);
        }
    }

    @Test
    void extraTrackedTasksArePagedInGroupsOfThree() {
        assertEquals(0, PlanetRegionHudState.pageIndex(0, 3));
        assertEquals(0, PlanetRegionHudState.pageIndex(40_000, 3));
        assertEquals(0, PlanetRegionHudState.pageIndex(7_999, 4));
        assertEquals(1, PlanetRegionHudState.pageIndex(8_000, 4));
        assertEquals(0, PlanetRegionHudState.pageIndex(16_000, 4));
        assertEquals(1, PlanetRegionHudState.pageIndex(8_000, 7));
        assertEquals(2, PlanetRegionHudState.pageIndex(16_000, 7));
        assertEquals(0, PlanetRegionHudState.pageIndex(24_000, 7));
    }

    @Test
    void nonnumericAmountsUseShortStatusLabels() {
        assertEquals("Finish tutorial [Done]", PlanetRegionHudState.formatRow(
                new PlanetRegionHudState.Task("a", "", "", "Finish tutorial", "COMPLETE", 100)
        ));
        assertEquals("Finish tutorial [Pending]", PlanetRegionHudState.formatRow(
                new PlanetRegionHudState.Task("a", "", "", "Finish tutorial", "IN PROGRESS", 0)
        ));
    }

    @Test
    void changingProgressDoesNotResetTheCarousel() {
        final UUID playerId = UUID.randomUUID();
        try {
            PlanetRegionHudState.updateTracked(playerId, List.of(new PlanetRegionHudState.Task("a", "A 10%", "A", "Break blocks", "1 / 10", 10), new PlanetRegionHudState.Task("b", "B 0%", "B", "Earn points", "0 / 10", 0)));
            PlanetRegionHudState.updateTracked(playerId, List.of(new PlanetRegionHudState.Task("a", "A 15%", "A", "Break blocks", "2 / 10", 15), new PlanetRegionHudState.Task("b", "B 0%", "B", "Earn points", "0 / 10", 0)));
            assertEquals("A 15%", PlanetRegionHudState.currentTrackedLine(playerId));
        } finally {
            PlanetRegionHudState.clear(playerId);
        }
    }
}
