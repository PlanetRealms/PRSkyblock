package com.planetrealms.skyblock.planet.region;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.IntStream;

@PRJsonAdapter(PlanetRegionsConfig.class)
public final class PlanetRegionsConfigAdapter implements JsonDeserializer<PlanetRegionsConfig> {
    
    @Override
    public PlanetRegionsConfig deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        final JsonObject root = json.getAsJsonObject();
        final String startingRegion = root.get("startingRegion").getAsString();

        // Support both the new and previous root field names.
        JsonObject definitions = root.getAsJsonObject("regions");
        if (definitions == null)
            definitions = root.getAsJsonObject("regionsConfig");

        if (definitions == null || definitions.entrySet().isEmpty())
            throw new JsonParseException("Region map is empty");

        final Map<String, PlanetRegion> regions = new HashMap<>();

        for (final var entry : definitions.entrySet()) {
            final String id = entry.getKey();
            final JsonObject definition = entry.getValue().getAsJsonObject();

            // Region geometry
            final JsonArray columns = definition.getAsJsonArray("columns");
            if (columns == null || columns.isEmpty())
                throw new JsonParseException("Missing columns for region " + id);

            final Set<Long> owned = new HashSet<>(columns.size());

            for (final JsonElement column : columns) {
                final JsonArray pair = column.getAsJsonArray();

                if (pair.size() != 2)
                    throw new JsonParseException("Expected [x, z] in region " + id);

                final long key = PlanetBorder.key(
                        pair.get(0).getAsInt(),
                        pair.get(1).getAsInt()
                );

                if (!owned.add(key))
                    throw new JsonParseException("Duplicate column in region " + id);
            }

            // Display
            final Component displayName = context.deserialize(definition.get("displayName"), Component.class);
            final Component borderHologramText = context.deserialize(definition.get("borderHologramText"), Component.class);

            // Unlock connections
            final Set<String> unlocksRegions = context.deserialize(
                    definition.get("unlocksRegions"),
                    new TypeToken<Set<String>>() {
                    }.getType()
            );

            // Requirements
            final List<PlanetRegionRequirement> requirements = new ArrayList<>();
            final JsonArray rawRequirements = definition.getAsJsonArray("requirements");

            if (rawRequirements != null) {
                for (final JsonElement raw : rawRequirements) {
                    final JsonObject requirementJson = raw.getAsJsonObject();
                    final boolean wrapped = requirementJson.has("requirement");

                    final ActionRequirement requirement = context.deserialize(
                            wrapped ? requirementJson.get("requirement") : raw,
                            ActionRequirement.class
                    );

                    if (requirement == null)
                        throw new JsonParseException("Null requirement in region " + id);

                    final String thresholdMessage = requirementJson.get("thresholdMessage").getAsString();

                    requirements.add(new PlanetRegionRequirement(
                            requirement,
                            thresholdMessage
                    ));
                }
            }

            // Progress configuration
            final int[] progressRequirements = definition.has("progressRequirements")
                    ? context.deserialize(definition.get("progressRequirements"), int[].class)
                    : IntStream.rangeClosed(1, requirements.size()).toArray();

            final float[] progressIntervals = definition.has("progressIntervals")
                    ? context.deserialize(definition.get("progressIntervals"), float[].class)
                    : new float[]{25f, 50f, 75f, 100f};

            if (progressRequirements == null || progressIntervals == null)
                throw new JsonParseException("Null progress configuration in region " + id);

            for (final int index : progressRequirements) {
                if (index < 1 || index > requirements.size())
                    throw new JsonParseException(
                            "Invalid progress requirement index " + index + " in region " + id
                    );
            }

            for (final float threshold : progressIntervals) {
                if (!Float.isFinite(threshold) || threshold < 0 || threshold > 100)
                    throw new JsonParseException(
                            "Invalid progress threshold " + threshold + " in region " + id
                    );
            }

            // Unlock actions
            final List<String> initiatorActions = context.deserialize(
                    definition.get("actionsForInitiator"),
                    new TypeToken<List<String>>() {
                    }.getType()
            );

            final List<String> memberActions = context.deserialize(
                    definition.get("actionsForMembers"),
                    new TypeToken<List<String>>() {
                    }.getType()
            );

            // Lock status items
            final JsonElement rawStatusItems = definition.has("statusItems")
                    ? definition.get("statusItems")
                    : definition.get("lockStatusItems");

            final Map<PlanetRegionLockStatus, ConfigItemBuilder> lockStatusItems;

            if (rawStatusItems != null) {
                lockStatusItems = context.deserialize(
                        rawStatusItems,
                        new TypeToken<Map<PlanetRegionLockStatus, ConfigItemBuilder>>() {
                        }.getType()
                );
            } else {
                lockStatusItems = Map.of();
            }

            if (lockStatusItems == null)
                throw new JsonParseException("Null status items in region " + id);

            // Content unlocked by this region
            final Set<Material> unlockedMaterials = context.deserialize(
                    definition.get("unlockedMaterials"),
                    new TypeToken<Set<Material>>() {
                    }.getType()
            );
            final Set<String> unlockedSpawners = context.deserialize(
                    definition.get("unlockedSpawners"),
                    new TypeToken<Set<String>>() {
                    }.getType()
            );
            final Set<String> unlockedGenerators = context.deserialize(
                    definition.get("unlockedGenerators"),
                    new TypeToken<Set<String>>() {
                    }.getType()
            );

            regions.put(id, new PlanetRegion(
                    id,
                    displayName,
                    PlanetBorder.fromCells(owned),
                    borderHologramText,
                    unlocksRegions,
                    requirements,
                    progressRequirements,
                    progressIntervals,
                    initiatorActions,
                    memberActions,
                    lockStatusItems,
                    unlockedMaterials,
                    unlockedSpawners,
                    unlockedGenerators
            ));
        }

        try {
            final PlanetRegionsConfig config = new PlanetRegionsConfig(startingRegion, regions);
            config.validate();
            return config;
        } catch (IllegalArgumentException | IllegalStateException error) {
            throw new JsonParseException("Invalid region configuration", error);
        }
    }
}