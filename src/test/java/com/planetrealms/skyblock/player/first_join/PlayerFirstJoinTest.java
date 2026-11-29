package com.planetrealms.skyblock.player.first_join;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.player.tp.data.RemoteTeleportData;
import com.planetrealms.skyblock.player.tp.data.adapter.RemoteTeleportDataAdapter;
import com.planetrealms.skyblock.player.tp.data.impl.RemoteTeleportPlanetData;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PlayerFirstJoinTest {

    @Test
    void testPlanetDataFirstJoin() {
        final PlanetData planet = new PlanetData();
        assertFalse(planet.isFirstJoin(), "No-arg constructed PlanetData (e.g. from Morphia) should have firstJoin=false");

        planet.setFirstJoin(true);
        assertTrue(planet.isFirstJoin());

        planet.setFirstJoin(false);
        assertFalse(planet.isFirstJoin(), "firstJoin should be updated to false after join");
    }

    @Test
    void testRemoteTeleportPlanetDataSerialization() {
        final Gson gson = new GsonBuilder()
                .registerTypeHierarchyAdapter(RemoteTeleportData.class, new RemoteTeleportDataAdapter())
                .create();

        final UUID planetId = UUID.randomUUID();
        final RemoteTeleportPlanetData data = new RemoteTeleportPlanetData(planetId, false, true);

        assertTrue(data.isFirstJoin());
        assertFalse(data.isWarp());
        assertEquals(planetId, data.getTarget());

        final String json = gson.toJson(data);
        assertTrue(json.contains("\"firstJoin\":true"));

        final RemoteTeleportData<?> deserialized = gson.fromJson(json, RemoteTeleportData.class);
        assertInstanceOf(RemoteTeleportPlanetData.class, deserialized);
        final RemoteTeleportPlanetData deserializedPlanetData = (RemoteTeleportPlanetData) deserialized;

        assertEquals(planetId, deserializedPlanetData.getTarget());
        assertFalse(deserializedPlanetData.isWarp());
        assertTrue(deserializedPlanetData.isFirstJoin());
    }

    @Test
    void testRemoteTeleportPlanetDataBackwardsCompatibility() {
        final Gson gson = new GsonBuilder()
                .registerTypeHierarchyAdapter(RemoteTeleportData.class, new RemoteTeleportDataAdapter())
                .create();

        final UUID planetId = UUID.randomUUID();
        // JSON without firstJoin field (as in legacy format)
        final String legacyJson = "{\"type\":\"PLANET\",\"target\":\"" + planetId + "\",\"warp\":false}";

        final RemoteTeleportData<?> deserialized = gson.fromJson(legacyJson, RemoteTeleportData.class);
        assertInstanceOf(RemoteTeleportPlanetData.class, deserialized);
        final RemoteTeleportPlanetData deserializedPlanetData = (RemoteTeleportPlanetData) deserialized;

        assertEquals(planetId, deserializedPlanetData.getTarget());
        assertFalse(deserializedPlanetData.isWarp());
        assertFalse(deserializedPlanetData.isFirstJoin(), "Legacy JSON missing firstJoin should default to false");
    }

    @Test
    void testServerFirstJoinSettingsUppercaseConfig() {
        final String yaml = """
                LOBBY:
                  delay-ticks: 30
                  console-commands:
                    - "give <player> diamond"
                  player-commands:
                    - "spawn"
                PLANETS:
                  delay-ticks: 50
                  console-commands: []
                  player-commands:
                    - "tutorial"
                """;
        final YamlConfiguration config = YamlConfiguration.loadConfiguration(new StringReader(yaml));
        final var map = PlayerFirstJoinConfig.parseServerSettings(config);

        assertNotNull(map.get(ProtocolServerType.LOBBY));
        assertEquals(30, map.get(ProtocolServerType.LOBBY).delayTicks());
        assertEquals(1, map.get(ProtocolServerType.LOBBY).consoleCommands().size());
        assertEquals("give <player> diamond", map.get(ProtocolServerType.LOBBY).consoleCommands().getFirst());
        assertEquals(1, map.get(ProtocolServerType.LOBBY).playerCommands().size());
        assertEquals("spawn", map.get(ProtocolServerType.LOBBY).playerCommands().getFirst());

        assertNotNull(map.get(ProtocolServerType.PLANETS));
        assertEquals(50, map.get(ProtocolServerType.PLANETS).delayTicks());
        assertTrue(map.get(ProtocolServerType.PLANETS).consoleCommands().isEmpty());
        assertEquals(1, map.get(ProtocolServerType.PLANETS).playerCommands().size());
        assertEquals("tutorial", map.get(ProtocolServerType.PLANETS).playerCommands().getFirst());

        assertNull(map.get(ProtocolServerType.NETHER));
    }

    @Test
    void testServerFirstJoinSettingsLegacyFallback() {
        final String legacyYaml = """
                console-commands:
                  - "adminpet give alien black <player>"
                """;
        final YamlConfiguration config = YamlConfiguration.loadConfiguration(new StringReader(legacyYaml));
        final var map = PlayerFirstJoinConfig.parseServerSettings(config);

        assertNotNull(map.get(ProtocolServerType.LOBBY));
        assertEquals(40, map.get(ProtocolServerType.LOBBY).delayTicks());
        assertEquals(1, map.get(ProtocolServerType.LOBBY).consoleCommands().size());
        assertEquals("adminpet give alien black <player>", map.get(ProtocolServerType.LOBBY).consoleCommands().getFirst());
        assertTrue(map.get(ProtocolServerType.LOBBY).playerCommands().isEmpty());
    }
}
