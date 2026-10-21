package com.planetrealms.skyblock.planet.region;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeStatus;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Imports the exact filled X/Z columns exported by the standalone PRRegionTool.
 */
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
            // PRRegionTool exports plain ActionRequirement objects. Also support
            // the former PlanetLevelRequirement envelope with thresholdMessage.
            final List<PlanetLevelRequirement> details = new ArrayList<>();
            if (rawRequirements != null) {
                for (final JsonElement raw : rawRequirements) {
                    final JsonObject requirementJson = raw.getAsJsonObject();
                    final boolean wrapped = requirementJson.has("requirement");
                    final ActionRequirement requirement = context.deserialize(
                            wrapped
                                    ? requirementJson.get("requirement")
                                    : raw,
                            ActionRequirement.class
                    );
                    final String message = wrapped && requirementJson.has("thresholdMessage")
                            ? requirementJson.get("thresholdMessage").getAsString()
                            : "";
                    details.add(new PlanetLevelRequirement(requirement, message));
                }
            }

            final Map<PlanetLevelUpgradeStatus, ConfigItemBuilder> items =
                    definition.has("statusItems")
                            ? context.deserialize(definition.get("statusItems"),
                            new TypeToken<Map<PlanetLevelUpgradeStatus, ConfigItemBuilder>>() {
                            }.getType())
                            : Map.of();

            final int[] progressRequirements = definition.has("progressRequirements")
                    ? context.deserialize(definition.get("progressRequirements"), int[].class)
                    : IntStream.rangeClosed(1, details.size()).toArray();

            final float[] progressIntervals = definition.has("progressIntervals")
                    ? context.deserialize(definition.get("progressIntervals"), float[].class)
                    : new float[]{25f, 50f, 75f, 100f};

            final List<String> initiatorActions = definition.has("actionsForInitiator")
                    ? context.deserialize(definition.get("actionsForInitiator"),
                    new TypeToken<List<String>>() {
                    }.getType())
                    : List.of();

            final List<String> memberActions = definition.has("actionsForMembers")
                    ? context.deserialize(definition.get("actionsForMembers"),
                    new TypeToken<List<String>>() {
                    }.getType())
                    : List.of();

            final String displayName = definition.has("displayName")
                    ? definition.get("displayName").getAsString()
                    : definition.has("name")
                    ? definition.get("name").getAsString()
                    : entry.getKey();
            final String borderText = definition.has("borderText")
                    ? definition.get("borderText").getAsString()
                    : PlanetRegion.DEFAULT_BORDER_TEXT;
            if (displayName.isBlank() || borderText.isBlank())
                throw new JsonParseException("Empty displayName or borderText for " + entry.getKey());

            if (items == null
                    || progressRequirements == null
                    || progressIntervals == null
                    || initiatorActions == null
                    || memberActions == null
            )
                throw new JsonParseException("Null upgrade metadata in region " + entry.getKey());

            for (final int index : progressRequirements) {
                if (index < 1 || index > details.size())
                    throw new JsonParseException("Invalid progress requirement index " + index + " in " + entry.getKey());
            }
            for (final float threshold : progressIntervals) {
                if (!Float.isFinite(threshold) || threshold < 0 || threshold > 100)
                    throw new JsonParseException("Invalid progress threshold in " + entry.getKey());
            }

            final PlanetLevelUpgrade levelUpgrade = new PlanetLevelUpgrade(
                    displayName, items, details, progressRequirements, progressIntervals,
                    initiatorActions, memberActions
            );
            regions.put(entry.getKey(), new PlanetRegion(
                    PlanetBorder.fromCells(owned), unlocks,
                    details.stream().map(PlanetLevelRequirement::requirement).toList(), levelUpgrade, borderText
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
