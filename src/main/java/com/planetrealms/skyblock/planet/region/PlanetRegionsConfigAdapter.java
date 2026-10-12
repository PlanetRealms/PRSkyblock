package com.planetrealms.skyblock.planet.region;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Imports the exact filled X/Z columns exported by the standalone PRRegionTool. */
@PRJsonAdapter(PlanetRegionsConfig.class)
public final class PlanetRegionsConfigAdapter implements JsonDeserializer<PlanetRegionsConfig> {
    @Override
    public PlanetRegionsConfig deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        final JsonObject root = json.getAsJsonObject();
        final String startingRegion = root.get("startingRegion").getAsString();
        final JsonObject definitions = root.getAsJsonObject("regions");
        if (definitions == null || definitions.entrySet().isEmpty())
            throw new JsonParseException("Region map is empty");

        final Map<String, PlanetRegion> regions = new HashMap<>();
        for (final var entry : definitions.entrySet()) {
            final JsonObject definition = entry.getValue().getAsJsonObject();
            final JsonArray points = definition.getAsJsonArray("columns");
            if (points == null || points.isEmpty())
                throw new JsonParseException("Missing columns for " + entry.getKey());

            final Set<Long> owned = new HashSet<>(points.size());
            for (final JsonElement point : points) {
                final JsonArray pair = point.getAsJsonArray();
                if (pair.size() != 2)
                    throw new JsonParseException("Expected [x, z] in " + entry.getKey());
                final long key = PlanetBorder.key(pair.get(0).getAsInt(), pair.get(1).getAsInt());
                if (!owned.add(key))
                    throw new JsonParseException("Duplicate column in " + entry.getKey());
            }

            final Set<String> unlocks = new HashSet<>();
            final JsonArray links = definition.getAsJsonArray("unlocks");
            if (links != null) {
                for (final JsonElement link : links) {
                    final String id = link.getAsString();
                    if (!unlocks.add(id))
                        throw new JsonParseException("Duplicate unlock link for " + entry.getKey() + ": " + id);
                }
            }

            final JsonArray rawRequirements = definition.getAsJsonArray("requirements");
            final List<ActionRequirement> requirements = rawRequirements == null
                    ? List.of()
                    : context.deserialize(
                            rawRequirements,
                            new TypeToken<List<ActionRequirement>>() {}.getType()
                    );

            regions.put(entry.getKey(), new PlanetRegion(
                    PlanetBorder.fromCells(owned), unlocks, requirements
            ));
        }

        try {
            final PlanetRegionsConfig config = new PlanetRegionsConfig(startingRegion, regions);
            config.validate();
            return config;
        } catch (IllegalArgumentException error) {
            throw new JsonParseException("Invalid region configuration", error);
        }
    }
}
