package com.planetrealms.skyblock.planet.region.hud;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlanetRegionTaskPresentationTest {
    @Test
    void descriptionUsesRequirementGoalAndStripsGuiStatus() {
        assertEquals(
                "Break 10 blocks in total",
                PlanetRegionTaskPresentation.description(
                        "<red>✘ Break <amount> blocks in total (<requirement_amount>/<amount>)",
                        Map.of("amount", "10"),
                        "9"
                )
        );
    }

    @Test
    void dailyDescriptionKeepsHumanReadableInstructions() {
        assertEquals(
                "Break 3 new blocks today",
                PlanetRegionTaskPresentation.description(
                        "<red>✘ Break <amount> new blocks today",
                        Map.of("amount", "3"),
                        "2"
                )
        );
    }

    @Test
    void closingColorTagsDoNotKeepDuplicateProgress() {
        assertEquals(
                "Break 10 blocks",
                PlanetRegionTaskPresentation.description(
                        "<red>✘ Break <amount> blocks (<requirement_amount>/<amount>)</red>",
                        Map.of("amount", "10"),
                        "9"
                )
        );
    }

    @Test
    void labelsAndNumbersAreBounded() {
        assertEquals("Hello…", PlanetRegionTaskPresentation.abbreviate("Hello World", 6));
        assertEquals("12,345", PlanetRegionTaskPresentation.formatNumber(12345));
        assertEquals("2.5", PlanetRegionTaskPresentation.formatNumber(2.5));
        assertEquals(90, PlanetRegionTaskPresentation.percentOf(0.9f));
        assertEquals(99, PlanetRegionTaskPresentation.percentOf(0.999f));
        assertEquals(100, PlanetRegionTaskPresentation.percentOf(1f));
    }
}
