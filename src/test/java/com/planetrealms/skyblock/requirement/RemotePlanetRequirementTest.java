package com.planetrealms.skyblock.requirement;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfigAdapter;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.requirement.planet.impl.*;
import com.planetrealms.skyblock.planet.activity.context.*;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RemotePlanetRequirementTest {

    private Gson gson;

    @BeforeEach
    void setUp() {
        gson = new GsonBuilder()
                .registerTypeHierarchyAdapter(Requirement.class, new RequirementAdapter())
                .registerTypeHierarchyAdapter(ActionRequirement.class, new RequirementAdapter())
                .registerTypeAdapter(PlanetRegionConfig.class, new PlanetRegionConfigAdapter())
                .create();
    }

    @Test
    void testCraftRequirementSerialization() {
        final RemotePlanetCraftRequirement req = new RemotePlanetCraftRequirement(
                "met", "notMet", List.of(), Material.STONE_PICKAXE, null, false, 5
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetCraftRequirement.class, deserialized);
        final RemotePlanetCraftRequirement craft = (RemotePlanetCraftRequirement) deserialized;
        assertEquals(Material.STONE_PICKAXE, craft.getMaterial());
        assertEquals(5, craft.getAmount());
    }

    @Test
    void testCraftRequirementEvaluation() {
        final PlanetData planet = new PlanetData();
        planet.getActivities().getItems().recordCraft(Material.STONE_PICKAXE, 3);
        final RemotePlanetData snapshot = RemotePlanetData.of(planet);
        final RemotePlanetRequirementContext ctx = new RemotePlanetRequirementContext(snapshot);

        final RemotePlanetCraftRequirement req = new RemotePlanetCraftRequirement(
                "met", "notMet", List.of(), Material.STONE_PICKAXE, null, false, 5
        );

        assertFalse(req.isMet(ctx));
        assertEquals(0.6f, req.getProgress(ctx), 0.001f);
        assertEquals(3, req.getCurrentValue(ctx));

        planet.getActivities().getItems().recordCraft(Material.STONE_PICKAXE, 2);
        final RemotePlanetData snapshot2 = RemotePlanetData.of(planet);
        final RemotePlanetRequirementContext ctx2 = new RemotePlanetRequirementContext(snapshot2);
        assertTrue(req.isMet(ctx2));
        assertEquals(1.0f, req.getProgress(ctx2), 0.001f);
    }

    @Test
    void testDistinctCraftRequirementEvaluation() {
        final PlanetData planet = new PlanetData();
        planet.getActivities().getItems().recordCraft(Material.STONE_SWORD, 1);
        planet.getActivities().getItems().recordCraft(Material.STONE_PICKAXE, 2);
        final RemotePlanetData snapshot = RemotePlanetData.of(planet);
        final RemotePlanetRequirementContext ctx = new RemotePlanetRequirementContext(snapshot);

        final RemotePlanetCraftRequirement req = new RemotePlanetCraftRequirement(
                "met", "notMet", List.of(), null,
                Set.of(Material.STONE_SWORD, Material.STONE_PICKAXE, Material.STONE_AXE),
                true, 2
        );

        assertTrue(req.isMet(ctx));
        assertEquals(2, req.getCurrentValue(ctx));
    }

    @Test
    void testBlockBreakRequirementEvaluation() {
        final PlanetData planet = new PlanetData();
        planet.getActivities().getBlocks().recordBreak(Material.STONE, null, true, null, 10);
        planet.getActivities().getBlocks().recordBreak(Material.DIAMOND_BLOCK, null, false, "mining_fatigue", 5);
        planet.getActivities().getBlocks().recordBreak(Material.OAK_LEAVES, "shears", false, null, 20);

        final RemotePlanetData snapshot = RemotePlanetData.of(planet);
        final RemotePlanetRequirementContext ctx = new RemotePlanetRequirementContext(snapshot);

        final RemotePlanetBlockBreakRequirement silkReq = new RemotePlanetBlockBreakRequirement(
                "met", "notMet", List.of(), Material.STONE, null, null, true, null, 10
        );
        assertTrue(silkReq.isMet(ctx));
        assertEquals(10, silkReq.getCurrentValue(ctx));

        final RemotePlanetBlockBreakRequirement effectReq = new RemotePlanetBlockBreakRequirement(
                "met", "notMet", List.of(), Material.DIAMOND_BLOCK, null, null, false, "mining_fatigue", 5
        );
        assertTrue(effectReq.isMet(ctx));
        assertEquals(5, effectReq.getCurrentValue(ctx));

        final RemotePlanetBlockBreakRequirement shearsReq = new RemotePlanetBlockBreakRequirement(
                "met", "notMet", List.of(), null, null, "shears", false, null, 20
        );
        assertTrue(shearsReq.isMet(ctx));
        assertEquals(20, shearsReq.getCurrentValue(ctx));
    }

    @Test
    void testEntityKillRequirementEvaluation() {
        final PlanetData planet = new PlanetData();
        planet.getActivities().getEntities().recordKill(EntityType.ZOMBIE, Material.DIAMOND_SWORD, false, 5);
        planet.getActivities().getEntities().recordKill(EntityType.CREEPER, null, true, 3);

        final RemotePlanetData snapshot = RemotePlanetData.of(planet);
        final RemotePlanetRequirementContext ctx = new RemotePlanetRequirementContext(snapshot);

        final RemotePlanetEntityKillRequirement weaponKill = new RemotePlanetEntityKillRequirement(
                "met", "notMet", List.of(), EntityType.ZOMBIE, Material.DIAMOND_SWORD, false, 5
        );
        assertTrue(weaponKill.isMet(ctx));
        assertEquals(5, weaponKill.getCurrentValue(ctx));

        final RemotePlanetEntityKillRequirement bareHandsKill = new RemotePlanetEntityKillRequirement(
                "met", "notMet", List.of(), null, null, true, 3
        );
        assertTrue(bareHandsKill.isMet(ctx));
        assertEquals(3, bareHandsKill.getCurrentValue(ctx));
    }

    @Test
    void testPlanetActivityContextDispatch() {
        final PlanetData planet = new PlanetData();
        planet.recordActivity(new CraftActivityContext(Material.DIAMOND_SWORD, 2));
        planet.recordActivity(new BlockBreakActivityContext(Material.OBSIDIAN, "diamond_pickaxe", false, null, 4));
        planet.recordActivity(new EntityKillActivityContext(EntityType.ENDERMAN, Material.NETHERITE_SWORD, false, 3));
        planet.recordActivity(new DistanceActivityContext(EntityType.HORSE, false, false, false, 250));

        final RemotePlanetData snapshot = RemotePlanetData.of(planet);
        assertEquals(2, snapshot.getActivities().getCrafted(Material.DIAMOND_SWORD, null, false));
        assertEquals(4, snapshot.getActivities().getBlockBreaks(Material.OBSIDIAN, null, null, false, null));
        assertEquals(3, snapshot.getActivities().getKills(EntityType.ENDERMAN, Material.NETHERITE_SWORD, false));
        assertEquals(250, snapshot.getActivities().getDistance(EntityType.HORSE, null, null, false));
    }

    @Test
    void testBreedRequirement() {
        final RemotePlanetBreedRequirement req = new RemotePlanetBreedRequirement(
                "met", "notMet", List.of(), EntityType.COW, 10
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetBreedRequirement.class, deserialized);
        assertEquals(EntityType.COW, ((RemotePlanetBreedRequirement) deserialized).getEntity());
        assertEquals(10, ((RemotePlanetBreedRequirement) deserialized).getAmount());
    }

    @Test
    void testInventoryRequirement() {
        final RemotePlanetInventoryRequirement req = new RemotePlanetInventoryRequirement(
                "met", "notMet", List.of(), "inv_test", Map.of(Material.IRON_INGOT, 64), 0
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetInventoryRequirement.class, deserialized);
        assertEquals("inv_test", ((RemotePlanetInventoryRequirement) deserialized).getKey());
    }

    @Test
    void testDistanceRequirement() {
        final RemotePlanetDistanceRequirement req = new RemotePlanetDistanceRequirement(
                "met", "notMet", List.of(), EntityType.HORSE, null, null, true, 500.0
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetDistanceRequirement.class, deserialized);
        final RemotePlanetDistanceRequirement dist = (RemotePlanetDistanceRequirement) deserialized;
        assertEquals(EntityType.HORSE, dist.getVehicle());
        assertTrue(dist.isContinuous());
        assertEquals(500.0, dist.getAmount());
    }

    @Test
    void testDurationRequirement() {
        final RemotePlanetDurationRequirement req = new RemotePlanetDurationRequirement(
                "met", "notMet", List.of(), "POISON", 42.0
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetDurationRequirement.class, deserialized);
        assertEquals("POISON", ((RemotePlanetDurationRequirement) deserialized).getCondition());
        assertEquals(42.0, ((RemotePlanetDurationRequirement) deserialized).getAmount());
    }

    @Test
    void testBlockPlaceRequirement() {
        final RemotePlanetBlockPlaceRequirement req = new RemotePlanetBlockPlaceRequirement(
                "met", "notMet", List.of(), Material.DIAMOND_BLOCK, null, 42, 42, 42, 1
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetBlockPlaceRequirement.class, deserialized);
        final RemotePlanetBlockPlaceRequirement place = (RemotePlanetBlockPlaceRequirement) deserialized;
        assertEquals(Material.DIAMOND_BLOCK, place.getMaterial());
        assertEquals(42, place.getX());
        assertEquals(42, place.getY());
        assertEquals(42, place.getZ());
    }

    @Test
    void testEntityKillRequirement() {
        final RemotePlanetEntityKillRequirement req = new RemotePlanetEntityKillRequirement(
                "met", "notMet", List.of(), EntityType.DROWNED, Material.TRIDENT, false, 42
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetEntityKillRequirement.class, deserialized);
        final RemotePlanetEntityKillRequirement kill = (RemotePlanetEntityKillRequirement) deserialized;
        assertEquals(EntityType.DROWNED, kill.getEntity());
        assertEquals(Material.TRIDENT, kill.getWeapon());
        assertEquals(42, kill.getAmount());
    }

    @Test
    void testDamageRequirement() {
        final RemotePlanetDamageRequirement req = new RemotePlanetDamageRequirement(
                "met", "notMet", List.of(), DamageCause.FALL, 1.0, 2
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetDamageRequirement.class, deserialized);
        final RemotePlanetDamageRequirement dmg = (RemotePlanetDamageRequirement) deserialized;
        assertEquals(DamageCause.FALL, dmg.getCause());
        assertEquals(1.0, dmg.getHealth());
        assertEquals(2, dmg.getAmount());
    }

    @Test
    void testBlockBreakRequirement() {
        final RemotePlanetBlockBreakRequirement req = new RemotePlanetBlockBreakRequirement(
                "met", "notMet", List.of(), Material.ICE, null, null, true, null, 128
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetBlockBreakRequirement.class, deserialized);
        final RemotePlanetBlockBreakRequirement brk = (RemotePlanetBlockBreakRequirement) deserialized;
        assertEquals(Material.ICE, brk.getMaterial());
        assertTrue(brk.isSilkTouch());
        assertEquals(128, brk.getAmount());
    }

    @Test
    void testItemBreakRequirement() {
        final RemotePlanetItemBreakRequirement req = new RemotePlanetItemBreakRequirement(
                "met", "notMet", List.of(), Material.DIAMOND_SWORD, null, 1
        );
        final String json = gson.toJson(req, Requirement.class);
        final Requirement<?> deserialized = gson.fromJson(json, Requirement.class);

        assertInstanceOf(RemotePlanetItemBreakRequirement.class, deserialized);
        final RemotePlanetItemBreakRequirement ibrk = (RemotePlanetItemBreakRequirement) deserialized;
        assertEquals(Material.DIAMOND_SWORD, ibrk.getMaterial());
        assertEquals(1, ibrk.getAmount());
    }

    @Test
    void testAllTwentyRegionConfigsDeserializeSuccessfully() {
        final List<String> regions = List.of(
                "spawn", "savanna", "desert", "red_desert", "ocean", "deep_ocean", "meadow",
                "mushroom_island", "ice_spikes", "birch_forrest", "nether_island", "taiga",
                "cherry_forrest", "beach", "jungle", "swamp", "dark_forrest", "warm_ocean",
                "icy_peaks", "mountain"
        );

        int totalRequirements = 0;
        for (final String region : regions) {
            final String path = "/planet/worlds/default/regions/" + region + ".json";
            final InputStream stream = getClass().getResourceAsStream(path);
            assertNotNull(stream, "Resource file not found: " + path);

            final PlanetRegionConfig config = gson.fromJson(
                    new InputStreamReader(stream, StandardCharsets.UTF_8),
                    PlanetRegionConfig.class
            );

            assertNotNull(config, "Config failed to deserialize: " + region);
            assertNotNull(config.requirements(), "Requirements list was null for: " + region);
            assertFalse(config.requirements().isEmpty(), "Requirements list was empty for: " + region);

            for (final var reqEntry : config.requirements()) {
                assertNotNull(reqEntry.requirement(), "ActionRequirement was null in " + region);
                totalRequirements++;
            }
        }

        assertEquals(114, totalRequirements, "Expected exactly 114 checks across the 20 regions");
    }
}
