package com.planetrealms.skyblock.planet.region.quest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.region.PlanetRegionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementAdapter;
import com.planetrealms.skyblock.requirement.defaults.impl.ConstantRequirement;
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetQuestRequirement;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class QuestProgressTest {
    private static QuestSpec spec(String extra) {
        return QuestSpec.parse(JsonParser.parseString("""
                {"type":"EVENT_COUNT","event":"ITEM_CRAFT","amount":5,
                 "metDescription":"Done","notMetDescription":"Pending",%s}
                """.formatted(extra)).getAsJsonObject());
    }

    @Test
    void distinctValuesSurviveSerializationButResetAtCalendarBoundary() {
        final QuestSpec spec = QuestProgressTest.spec("\"aggregation\":\"DISTINCT\",\"distinctBy\":\"material\"");
        final QuestState first = new QuestState().advance(10, 64, "STONE_SWORD", spec);
        final QuestState second = first.advance(10, 64, "STONE_SWORD", spec).advance(10, 64, "STONE_AXE", spec);
        assertEquals(1, first.getValue());
        assertEquals(2, second.getValue());
        final Gson gson = new Gson();
        final QuestState restored = gson.fromJson(gson.toJson(second), QuestState.class);
        assertEquals(2, restored.advance(10, 1, "STONE_SWORD", spec).getValue());
        assertEquals(1, restored.advance(11, 1, "STONE_SWORD", spec).getValue());
        assertThrows(UnsupportedOperationException.class, () -> first.getDistinct().add("bad"));
    }

    @Test
    void quantitiesAreCappedAndCompletedSetsDoNotGrow() {
        final QuestSpec sum = QuestProgressTest.spec("\"aggregation\":\"SUM\"");
        final QuestState completed = new QuestState().advance(0, 64, "", sum);
        assertEquals(5, completed.getValue());
        assertSame(completed, completed.advance(0, 64, "", sum));
        final QuestSpec count = QuestProgressTest.spec("\"aggregation\":\"COUNT\"");
        assertEquals(1, new QuestState().advance(0, 64, "", count).getValue());
    }

    @Test
    void continuousRunsUseTheBestIndividualRunRatherThanSummingRuns() {
        final QuestSpec spec = QuestSpec.parse(JsonParser.parseString("""
                {"type":"DISTANCE","amount":500,"continuous":true}
                """).getAsJsonObject());
        final QuestState state = new QuestState().advance(0, 300, "", spec).advance(0, 250, "", spec);
        assertEquals(300, state.getValue());
        assertEquals(500, state.advance(0, 500, "", spec).getValue());
    }

    @Test
    void stableKeysIgnoreOrderAndUnnamedKeysRemainCompatible() {
        final var requirement = new ConstantRequirement("done", "pending", List.of(), false);
        final var named = new PlanetRegionRequirement("q02", requirement, List.of());
        final var unnamed = new PlanetRegionRequirement(requirement, List.of());
        assertEquals(
                "spawn:ONCE:q02",
                PlanetRegionProgress.challengeKey("spawn", new PlanetRegionProgress.Entry(named, PlanetRegionProgress.Period.ONCE, 3))
        );
        assertEquals(
                "spawn:ONCE:q02",
                PlanetRegionProgress.challengeKey("spawn", new PlanetRegionProgress.Entry(named, PlanetRegionProgress.Period.ONCE, 9))
        );
        assertEquals(
                "spawn:DAILY:3",
                PlanetRegionProgress.challengeKey(
                        "spawn",
                        new PlanetRegionProgress.Entry(unnamed, PlanetRegionProgress.Period.DAILY, 3)
                )
        );
    }

    @Test
    void invalidSourcesFiltersAndImpossibleDistinctQuotasAreRejected() {
        for (String extra : List.of(
                "\"filters\":{\"unknown\":1}",
                "\"filters\":{\"material\":\"NOT_A_MATERIAL\"}",
                "\"filters\":{\"x\":{\"min\":10,\"max\":2}}",
                "\"aggregation\":\"DISTINCT\",\"distinctBy\":\"material\",\"filters\":{\"material\":[\"STONE\",\"DIRT\"]}",
                "\"continuous\":true"
        )) assertThrows(RuntimeException.class, () -> QuestProgressTest.spec(extra));
        assertThrows(JsonParseException.class, () -> QuestSources.fields("MISSING_BOSS_PLUGIN"));
    }

    @Test
    void typedFiltersRequireAllFieldsAndAllowAlternativesAndNumericRanges() {
        final QuestSpec spec = QuestProgressTest.spec("\"filters\":{\"material\":[\"STONE\",\"DIRT\"],\"x\":{\"min\":1,\"max\":3}}");
        assertTrue(spec.matches(Map.of("material", "DIRT", "x", 2)));
        assertFalse(spec.matches(Map.of("material", "DIRT", "x", 4)));
        assertFalse(spec.matches(Map.of("material", "DIRT")));
    }

    @Test
    void adapterRoundTripRetainsConfigAndRebindsWithoutSavedRuntimeKeys() {
        final Gson gson = new GsonBuilder().registerTypeHierarchyAdapter(Requirement.class, new RequirementAdapter()).create();
        final QuestSpec spec = QuestProgressTest.spec("\"filters\":{\"material\":\"CAKE\"}");
        final var original = new RemotePlanetQuestRequirement("Done", "Pending", List.of(), spec);
        original.bind("meadow:ONCE:q04", PlanetRegionProgress.Period.ONCE);
        final String serialized = gson.toJson(original, Requirement.class);
        assertFalse(serialized.contains("meadow:ONCE:q04"));
        final var restored = (RemotePlanetQuestRequirement) gson.fromJson(serialized, Requirement.class);
        restored.bind("meadow:ONCE:q04", PlanetRegionProgress.Period.ONCE);
        assertEquals(serialized, gson.toJson(restored, Requirement.class));
        assertThrows(IllegalArgumentException.class, () -> restored.bind("other", PlanetRegionProgress.Period.ONCE));
    }

    @Test
    void inventoryQuotasArePerMaterialAndExactCountsRejectSurplus() {
        final QuestSpec each = new QuestSpec(
                "INVENTORY", "INVENTORY", 1, QuestSpec.Aggregation.MAX, "", false,
                new JsonObject(), Map.of(Material.POPPY, 64, Material.DANDELION, 64),
                0, "STORAGE", new JsonObject()
        );
        assertFalse(each.matchesItems(Map.of(Material.POPPY, 127, Material.DANDELION, 1)));
        assertTrue(each.matchesItems(Map.of(Material.POPPY, 64, Material.DANDELION, 64)));
        final QuestSpec exact = new QuestSpec(
                "INVENTORY", "INVENTORY", 1, QuestSpec.Aggregation.MAX, "", false,
                new JsonObject(), Map.of(), 42, "STORAGE", new JsonObject()
        );
        assertTrue(exact.matchesItems(Map.of(Material.STONE, 42)));
        assertFalse(exact.matchesItems(Map.of(Material.STONE, 43)));
        assertFalse(exact.matchesItems(Map.of(Material.STONE, 21, Material.DIRT, 21)));
    }

    @Test
    void planetSnapshotsStayDetachedAfterLaterUpdates() {
        final PlanetData planet = new PlanetData();
        final Set<String> values = new HashSet<>(Set.of("STONE"));
        final QuestState first = new QuestState(0, 1, values);
        planet.setQuestProgress("spawn:ONCE:q02", first);
        final var snapshot = planet.getQuestProgress();
        values.clear();
        planet.setQuestProgress("spawn:ONCE:q02", new QuestState(0, 2, Set.of("STONE", "DIRT")));
        assertEquals(1, snapshot.get("spawn:ONCE:q02").getValue());
        assertEquals(Set.of("STONE"), snapshot.get("spawn:ONCE:q02").getDistinct());
        assertEquals(2, planet.getQuestProgress().get("spawn:ONCE:q02").getValue());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
    }

    @Test
    void shippedMaterialEntityNamesAndStableIdsMatchTheServerApi() throws Exception {
        final Path directory = Path.of("src/main/resources/planet/worlds/default/regions");
        try (var files = Files.list(directory)) {
            for (Path path : files.toList()) {
                final JsonObject region = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                final Set<String> ids = new HashSet<>();
                for (var entry : region.getAsJsonArray("requirements")) {
                    final var wrapper = entry.getAsJsonObject();
                    if (wrapper.has("id")) assertTrue(ids.add(wrapper.get("id").getAsString()), path.toString());
                    final var requirement = wrapper.getAsJsonObject("requirement");
                    if (requirement.has("items"))
                        for (String material : requirement.getAsJsonObject("items").keySet()) assertNotNull(Material.valueOf(material));
                    if (requirement.has("subTypes"))
                        for (var subtype : requirement.getAsJsonArray("subTypes")) {
                            final String source = requirement.get("source").getAsString();
                            if (source.equals("ENTITY_KILLS") || source.equals("MOBS_TAMED")) assertNotNull(EntityType.valueOf(subtype.getAsString()));
                            else assertNotNull(Material.valueOf(subtype.getAsString()));
                        }
                    if (requirement.has("filters")) {
                        for (var filter : requirement.getAsJsonObject("filters").entrySet()) {
                            final var values = filter.getValue().isJsonArray() ? filter.getValue().getAsJsonArray().asList() : List.of(filter.getValue());
                            for (var value : values) {
                                if (Set.of("material", "weapon", "surface", "block", "storageMaterial").contains(filter.getKey())) assertNotNull(Material.valueOf(value.getAsString()));
                                if (Set.of("entity", "vehicle", "projectile").contains(filter.getKey())) assertNotNull(EntityType.valueOf(value.getAsString()));
                                if (Set.of("cause").contains(filter.getKey())) assertNotNull(org.bukkit.event.entity.EntityDamageEvent.DamageCause.valueOf(value.getAsString()));
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    void fishCatchMatchesWaterCatchAndMaterialFilters() {
        final QuestSpec waterSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "FISH_CATCH",
                  "amount": 100,
                  "filters": { "waterCatch": true }
                }
                """).getAsJsonObject());
        assertTrue(waterSpec.matches(Map.of("waterCatch", true, "material", "COD")));
        assertFalse(waterSpec.matches(Map.of("waterCatch", false, "material", "COD")));

        final QuestSpec nautilusSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "FISH_CATCH",
                  "amount": 8,
                  "filters": { "material": "NAUTILUS_SHELL" }
                }
                """).getAsJsonObject());
        assertTrue(nautilusSpec.matches(Map.of("waterCatch", true, "material", "NAUTILUS_SHELL")));
        assertFalse(nautilusSpec.matches(Map.of("waterCatch", true, "material", "COD")));
    }

    @Test
    void itemSmithAggregatesDistinctTrims() {
        final QuestSpec trimSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "ITEM_SMITH",
                  "amount": 5,
                  "aggregation": "DISTINCT",
                  "distinctBy": "trim"
                }
                """).getAsJsonObject());
        QuestState state = new QuestState();
        state = state.advance(0, 1, "minecraft:sentry", trimSpec);
        state = state.advance(0, 1, "minecraft:sentry", trimSpec);
        state = state.advance(0, 1, "minecraft:vex", trimSpec);
        state = state.advance(0, 1, "minecraft:wild", trimSpec);
        state = state.advance(0, 1, "minecraft:coast", trimSpec);
        state = state.advance(0, 1, "minecraft:dune", trimSpec);
        assertEquals(5, state.getValue());
        assertEquals(Set.of("minecraft:sentry", "minecraft:vex", "minecraft:wild", "minecraft:coast", "minecraft:dune"), state.getDistinct());
    }

    @Test
    void entityBuildMatchesSnowmanAndIronGolem() {
        final QuestSpec snowSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "ENTITY_BUILD",
                  "amount": 25,
                  "filters": { "entity": "SNOW_GOLEM" }
                }
                """).getAsJsonObject());
        assertTrue(snowSpec.matches(Map.of("entity", "SNOW_GOLEM")));
        assertFalse(snowSpec.matches(Map.of("entity", "IRON_GOLEM")));

        final QuestSpec ironSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "ENTITY_BUILD",
                  "amount": 100,
                  "filters": { "entity": "IRON_GOLEM" }
                }
                """).getAsJsonObject());
        assertTrue(ironSpec.matches(Map.of("entity", "IRON_GOLEM")));
        assertFalse(ironSpec.matches(Map.of("entity", "SNOW_GOLEM")));
    }

    @Test
    void potionBrewAndBlockFertilizeMatchExpectedFilters() {
        final QuestSpec brewSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "POTION_BREW",
                  "amount": 64,
                  "filters": { "material": "POTION" }
                }
                """).getAsJsonObject());
        assertTrue(brewSpec.matches(Map.of("material", "POTION")));
        assertFalse(brewSpec.matches(Map.of("material", "GLASS_BOTTLE")));

        final QuestSpec fertilizeSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "BLOCK_FERTILIZE",
                  "amount": 1,
                  "filters": { "region": "warm_ocean" }
                }
                """).getAsJsonObject());
        assertTrue(fertilizeSpec.matches(Map.of("region", "warm_ocean")));
        assertFalse(fertilizeSpec.matches(Map.of("region", "ocean")));
    }

    @Test
    void entityMountDeathMatchesPigAndFallDamage() {
        final QuestSpec pigFallSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "ENTITY_MOUNT_DEATH",
                  "amount": 1,
                  "filters": { "entity": "PIG", "cause": "FALL" }
                }
                """).getAsJsonObject());
        assertTrue(pigFallSpec.matches(Map.of("entity", "PIG", "cause", "FALL")));
        assertFalse(pigFallSpec.matches(Map.of("entity", "HORSE", "cause", "FALL")));
        assertFalse(pigFallSpec.matches(Map.of("entity", "PIG", "cause", "LAVA")));
    }

    @Test
    void bucketEntityTracksDistinctVariants() {
        final QuestSpec nemoSpec = QuestSpec.parse(JsonParser.parseString("""
                {
                  "type": "EVENT_COUNT",
                  "event": "BUCKET_ENTITY",
                  "amount": 10,
                  "aggregation": "DISTINCT",
                  "distinctBy": "variant",
                  "filters": {
                    "entity": "TROPICAL_FISH"
                  }
                }
                """).getAsJsonObject());
        assertTrue(nemoSpec.matches(Map.of("entity", "TROPICAL_FISH")));
        assertFalse(nemoSpec.matches(Map.of("entity", "AXOLOTL")));

        QuestState state = new QuestState();
        state = state.advance(0, 1, "BETTY_RED_WHITE", nemoSpec);
        state = state.advance(0, 1, "BETTY_RED_WHITE", nemoSpec);
        state = state.advance(0, 1, "STRIPEY_ORANGE_GRAY", nemoSpec);
        assertEquals(2, state.getValue());
        assertEquals(Set.of("BETTY_RED_WHITE", "STRIPEY_ORANGE_GRAY"), state.getDistinct());
    }
}
