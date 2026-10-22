package com.planetrealms.skyblock.planet.region;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.IntStream;

@PRJsonAdapter(PlanetRegionConfig.class)
public final class PlanetRegionConfigAdapter implements JsonDeserializer<PlanetRegionConfig> {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    @Override
    public PlanetRegionConfig deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        final JsonObject object = json.getAsJsonObject();

        final String id = object.get("id").getAsString();

        // Region geometry
        final JsonArray columns = object.getAsJsonArray("columns");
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
        final String displayName = getString(object, "displayName", id);
        final String borderHologramText = getString(object, "borderHologramText", "");

        if (displayName.isBlank())
            throw new JsonParseException("Empty displayName for region " + id);

        // Unlock connections
        final Set<String> unlocksRegions = getStringSet(object, "unlocksRegions", context);

        // Requirements
        final List<PlanetRegionRequirement> requirements = new ArrayList<>();
        final JsonArray rawRequirements = object.getAsJsonArray("requirements");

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

                final String thresholdMessage = wrapped
                        ? getString(requirementJson, "thresholdMessage", "")
                        : "";

                requirements.add(new PlanetRegionRequirement(
                        requirement,
                        thresholdMessage
                ));
            }
        }

        // Progress configuration
        final int[] progressRequirements = object.has("progressRequirements")
                ? context.deserialize(object.get("progressRequirements"), int[].class)
                : IntStream.rangeClosed(1, requirements.size()).toArray();

        final float[] progressIntervals = object.has("progressIntervals")
                ? context.deserialize(object.get("progressIntervals"), float[].class)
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
        final List<String> initiatorActions = getStringList(
                object, "actionsForInitiator", context
        );

        final List<String> memberActions = getStringList(
                object, "actionsForMembers", context
        );

        // Lock status items
        final JsonElement rawStatusItems = object.get("lockStatusItems");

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
        final Set<Material> unlockedMaterials = getMaterials(object, context);
        final Set<String> unlockedSpawners = getStringSet(
                object, "unlockedSpawners", context
        );
        final Set<String> unlockedGenerators = getStringSet(
                object, "unlockedGenerators", context
        );

        return new PlanetRegionConfig(
                id,
                MINI_MESSAGE.deserialize(displayName),
                PlanetBorder.fromCells(owned),
                borderHologramText,
                Set.copyOf(unlocksRegions),
                List.copyOf(requirements),
                progressRequirements,
                progressIntervals,
                List.copyOf(initiatorActions),
                List.copyOf(memberActions),
                Map.copyOf(lockStatusItems),
                Set.copyOf(unlockedMaterials),
                Set.copyOf(unlockedSpawners),
                Set.copyOf(unlockedGenerators)
        );
    }

    private static String getString(JsonObject object, String key, String fallback) {
        if (!object.has(key))
            return fallback;

        final JsonElement value = object.get(key);
        if (value == null || value.isJsonNull())
            throw new JsonParseException("Null value for " + key);

        return value.getAsString();
    }

    private static List<String> getStringList(
            JsonObject object,
            String key,
            JsonDeserializationContext context
    ) {
        if (!object.has(key))
            return List.of();

        final List<String> values = context.deserialize(
                object.get(key),
                new TypeToken<List<String>>() {
                }.getType()
        );

        if (values == null)
            throw new JsonParseException("Null list for " + key);

        return List.copyOf(values);
    }

    private static Set<String> getStringSet(
            JsonObject object,
            String key,
            JsonDeserializationContext context
    ) {
        if (!object.has(key))
            return Set.of();

        final Set<String> values = context.deserialize(
                object.get(key),
                new TypeToken<Set<String>>() {
                }.getType()
        );

        if (values == null)
            throw new JsonParseException("Null set for " + key);

        return Set.copyOf(values);
    }

    private static Set<Material> getMaterials(
            JsonObject object,
            JsonDeserializationContext context
    ) {
        if (!object.has("unlockedMaterials"))
            return Set.of();

        final Set<Material> materials = context.deserialize(
                object.get("unlockedMaterials"),
                new TypeToken<Set<Material>>() {
                }.getType()
        );

        if (materials == null || materials.contains(null))
            throw new JsonParseException("Invalid unlockedMaterials configuration");

        return Set.copyOf(materials);
    }
}