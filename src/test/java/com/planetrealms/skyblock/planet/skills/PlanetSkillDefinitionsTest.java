package com.planetrealms.skyblock.planet.skills;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PlanetSkillDefinitionsTest {

    @Test
    void sevenSkillsHaveMatchingConfigurationAndGuiButtons() {
        assertEquals(
                Set.of("MINING", "FISHING", "FARMING", "HUNTING", "SMELTING", "TAMING", "WOODCUTTING"),
                Arrays.stream(PlanetSkillType.values()).map(Enum::name).collect(Collectors.toSet())
        );

        final JsonObject gui = loadJson("guis/planet_skills_main.json");
        for (PlanetSkillType skill : PlanetSkillType.values()) {
            final String name = skill.name().toLowerCase();
            final JsonObject config = loadJson("planet/skills/" + name + ".json");
            assertEquals(skill.name(), config.get("skillType").getAsString());
            assertFalse(config.getAsJsonObject("subtypeConfigs").isEmpty(), name);
            assertTrue(gui.getAsJsonObject("items").has(name), name);
        }
        assertFalse(gui.getAsJsonObject("items").has("slaying"));
    }

    private static JsonObject loadJson(String resource) {
        try (InputStream stream = PlanetSkillDefinitionsTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull(stream, resource);
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (java.io.IOException exception) {
            throw new AssertionError(resource, exception);
        }
    }
}
