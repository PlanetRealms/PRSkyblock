package com.planetrealms.skyblock.planet.region;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.google.common.reflect.TypeToken;
import java.util.List;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Parses and validates all regions at template load time. */
@PRJsonAdapter(PlanetRegions.class)
public final class PlanetRegionsAdapter implements JsonDeserializer<PlanetRegions> {
    @Override
    public PlanetRegions deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        final JsonObject root = json.getAsJsonObject();
        final String starting = root.get("startingRegion").getAsString();
        final Map<String, PlanetRegions.Region> result = new HashMap<>();

        for (final var entry : root.getAsJsonObject("regions").entrySet()) {
            final JsonObject definition = entry.getValue().getAsJsonObject();
            final Set<PlanetBorder.BlockPosition> columns = new HashSet<>();
            for (final JsonElement coordinate : definition.getAsJsonArray("columns")) {
                final JsonArray pair = coordinate.getAsJsonArray();
                if (pair.size() != 2)
                    throw new JsonParseException("Invalid [x,z] column in " + entry.getKey());

                columns.add(new PlanetBorder.BlockPosition(
                        pair.get(0).getAsInt(), pair.get(1).getAsInt()
                ));
            }

            final Set<String> unlocks = new HashSet<>();
            final JsonArray links = definition.getAsJsonArray("unlocks");
            if (links != null) {
                for (final JsonElement link : links)
                    unlocks.add(link.getAsString());
            }
            final JsonArray requirementsJson = definition.getAsJsonArray("requirements");
            final List<ActionRequirement> requirements = requirementsJson == null
                    ? List.of()
                    : context.deserialize(requirementsJson,
                            new TypeToken<List<ActionRequirement>>() {}.getType());
            result.put(entry.getKey(), new PlanetRegions.Region(columns, unlocks, requirements));
        }

        try {
            return new PlanetRegions(starting, result);
        } catch (IllegalArgumentException exception) {
            throw new JsonParseException("Invalid planet region layout", exception);
        }
    }
}
