package com.planetrealms.skyblock.planet.region;

import com.google.gson.GsonBuilder;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Regression tests for precise region ownership and generated boundary loops. */
class PlanetRegionsConfigTest {
    @Test
    void sharedBoundariesDisappearButOuterWallsStay() {
        final PlanetRegionsConfig regions = new PlanetRegionsConfig(
                "spawn", Map.of(
                        "spawn", region(rect(0, 0, 6, 6), Set.of("forest")),
                        "forest", region(rect(7, 0, 13, 6), Set.of())
                )
        );

        assertDoesNotThrow(regions::validate);
        assertTrue(regions.canUnlock(Set.of("spawn"), "forest"));
        assertFalse(regions.canUnlock(Set.of("forest"), "spawn"));

        final PlanetBorder before = regions.border(Set.of("spawn"));
        final PlanetBorder after = regions.border(Set.of("spawn", "forest"));

        assertFalse(before.contains(9, 3));
        assertTrue(after.contains(9, 3));
        assertFalse(after.isBorder(6, 3));
        assertFalse(after.isBorder(7, 3));
        assertTrue(after.isBorder(13, 3));
    }

    @Test
    void directionalLinksMustMatchActualAdjacency() {
        assertThrows(IllegalArgumentException.class, () ->
                new PlanetRegionsConfig("spawn", Map.of(
                        "spawn", region(rect(0, 0, 5, 5), Set.of("forest")),
                        "forest", region(rect(9, 0, 14, 5), Set.of())
                )).validate()
        );

        assertThrows(IllegalArgumentException.class, () ->
                new PlanetRegionsConfig("spawn", Map.of(
                        "spawn", region(rect(0, 0, 5, 5), Set.of()),
                        "forest", region(rect(6, 0, 11, 5), Set.of())
                )).validate()
        );
    }

    @Test
    void overlappingAndDisconnectedRegionsAreRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                new PlanetRegionsConfig("spawn", Map.of(
                        "spawn", region(rect(0, 0, 5, 5), Set.of("forest")),
                        "forest", region(rect(5, 0, 10, 5), Set.of())
                )).validate()
        );

        final Set<Long> disconnected = rect(0, 0, 3, 3);
        disconnected.addAll(rect(10, 10, 13, 13));
        assertThrows(IllegalArgumentException.class, () ->
                new PlanetRegionsConfig("spawn", Map.of(
                        "spawn", region(disconnected, Set.of())
                )).validate()
        );
    }

    @Test
    void enclosedLockedPocketRetainsInnerWall() {
        final Set<Long> ring = rect(0, 0, 11, 11);
        for (int x = 4; x <= 7; x++)
            for (int z = 4; z <= 7; z++)
                ring.remove(PlanetBorder.key(x, z));

        final PlanetBorder border = PlanetBorder.fromCells(ring);
        assertTrue(border.contains(2, 2));
        assertFalse(border.contains(5, 5));
        assertTrue(border.isBorder(3, 5));
        assertFalse(border.getOutline().contains(4.5, 4.5, 0.43));
        assertTrue(border.getOutline().getSegments().size() >= 8);
    }

    @Test
    void fastMovementCannotCrossIntoLockedColumns() {
        final PlanetBorder border = PlanetBorder.fromCells(rect(0, 0, 7, 7));
        final var end = border.getOutline().constrain(5.5, 5.5, 10.5, 5.5, 0.43);
        assertTrue(border.getOutline().contains(end.x(), end.z(), 0.43));
        assertTrue(end.x() < 8);
    }

    @Test
    void lockingCannotStrandUnlockedRegions() {
        final PlanetRegionsConfig regions = new PlanetRegionsConfig(
                "spawn", Map.of(
                        "spawn", region(rect(0, 0, 0, 0), Set.of("middle")),
                        "middle", region(rect(1, 0, 1, 0), Set.of("end")),
                        "end", region(rect(2, 0, 2, 0), Set.of())
                )
        );

        assertDoesNotThrow(regions::validate);
        assertFalse(regions.canLock(Set.of("spawn", "middle", "end"), "spawn"));
        assertFalse(regions.canLock(Set.of("spawn", "middle", "end"), "middle"));
        assertTrue(regions.canLock(Set.of("spawn", "middle", "end"), "end"));
    }

    @Test
    void exportedColumnFormatLoadsWithoutSkyblockEditorClasses() {
        final String json = """
                {
                  "startingRegion": "spawn",
                  "regions": {
                    "spawn": {
                      "columns": [
                        [0,0], [1,0], [2,0],
                        [0,1], [1,1], [2,1],
                        [0,2], [1,2], [2,2]
                      ],
                      "unlocks": [],
                      "requirements": []
                    }
                  }
                }
                """;
        final var gson = new GsonBuilder()
                .registerTypeAdapter(PlanetRegionsConfig.class, new PlanetRegionsConfigAdapter())
                .create();
        final PlanetRegionsConfig regions = gson.fromJson(json, PlanetRegionsConfig.class);
        assertEquals("spawn", regions.startingRegion());
        assertEquals(1, regions.regions().size());
        assertTrue(regions.border(Set.of("spawn")).contains(1, 1));
        assertFalse(regions.border(Set.of("spawn")).contains(3, 1));
    }

    private static PlanetRegion region(Set<Long> columns, Set<String> unlocks) {
        return new PlanetRegion(PlanetBorder.fromCells(columns), unlocks, List.of());
    }

    private static Set<Long> rect(int minX, int minZ, int maxX, int maxZ) {
        final Set<Long> columns = new HashSet<>();
        for (int x = minX; x <= maxX; x++)
            for (int z = minZ; z <= maxZ; z++)
                columns.add(PlanetBorder.key(x, z));
        return columns;
    }
}
