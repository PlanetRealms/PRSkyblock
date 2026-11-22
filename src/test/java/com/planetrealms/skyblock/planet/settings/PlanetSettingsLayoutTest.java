package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.planet.settings.config.PlanetSettingsConfig;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanetSettingsLayoutTest {

    @Test
    void fillsOpenCellsInPriorityOrderWhenSlotsAreOmitted() {
        final Map<String, PlanetSettingsConfig> settings = new LinkedHashMap<>();
        settings.put("first", new PlanetSettingsConfig(1, null, Map.of()));
        settings.put("second", new PlanetSettingsConfig(2, null, Map.of()));
        settings.put("third", new PlanetSettingsConfig(3, null, Map.of()));
        final Map<Integer, Integer> openSlots = Map.of(0, 1, 1, 3, 2, 10);

        assertEquals(
                Map.of("first", 1, "second", 3, "third", 10),
                PlanetSettingsLayout.resolveSlots(settings, 18, index -> openSlots.getOrDefault(index, -1))
        );
    }

    @Test
    void reservesExplicitSlotsBeforeFillingInOtherSettings() {
        final Map<String, PlanetSettingsConfig> settings = new LinkedHashMap<>();
        settings.put("automatic", new PlanetSettingsConfig(1, null, Map.of()));
        settings.put("configured", new PlanetSettingsConfig(2, 1, Map.of()));
        settings.put("duplicate", new PlanetSettingsConfig(3, 1, Map.of()));
        settings.put("outOfRange", new PlanetSettingsConfig(4, 9, Map.of()));
        settings.put("border", new PlanetSettingsConfig(5, 0, Map.of()));
        settings.put("overflow", new PlanetSettingsConfig(6, null, Map.of()));
        final Map<Integer, Integer> openSlots = Map.of(0, 1, 1, 3, 2, 5, 3, 7);

        assertEquals(
                Map.of("automatic", 3, "configured", 1, "duplicate", 5, "outOfRange", 7, "border", 0),
                PlanetSettingsLayout.resolveSlots(settings, 9, index -> openSlots.getOrDefault(index, -1))
        );
    }
}
