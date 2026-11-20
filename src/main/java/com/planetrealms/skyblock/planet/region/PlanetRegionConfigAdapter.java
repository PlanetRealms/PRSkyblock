package com.planetrealms.skyblock.planet.region;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@PRJsonAdapter(PlanetRegionConfig.class)
public final class PlanetRegionConfigAdapter implements JsonDeserializer<PlanetRegionConfig> {

    private static final Type STRING_LIST = new TypeToken<List<String>>() {}.getType();
    private static final Type STRING_SET = new TypeToken<Set<String>>() {}.getType();
    private static final Type MATERIAL_SET = new TypeToken<Set<Material>>() {}.getType();

    @Override
    public PlanetRegionConfig deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
        final JsonObject object = json.getAsJsonObject();
        final String id = object.get("id").getAsString();

        final JsonArray unlockRequirements = object.getAsJsonArray("unlockRequirements");
        if (unlockRequirements == null)
            throw new JsonParseException("Missing unlockRequirements in region " + id);

        final List<Long> columns = new ArrayList<>();
        for (final JsonElement element : object.getAsJsonArray("columns")) {
            final JsonArray pair = element.getAsJsonArray();
            if (pair.size() != 2)
                throw new JsonParseException("Expected [x, z] in region " + id);
            columns.add(PlanetBorder.key(pair.get(0).getAsInt(), pair.get(1).getAsInt()));
        }

        return new PlanetRegionConfig(
                id,
                MiniMessage.miniMessage().deserialize(object.get("displayName").getAsString()),
                object.get("guiConfig").getAsString(),
                PlanetRegionConfig.borderFromColumns(id, columns),
                object.get("memberBorderHologramReadyText").getAsString(),
                object.get("memberBorderHologramNoPointText").getAsString(),
                object.get("visitorBorderHologramText").getAsString(),
                object.has("entryDescription") ? object.get("entryDescription").getAsString() : "",
                object.has("entryDescriptionFirstVisitOnly") && object.get("entryDescriptionFirstVisitOnly").getAsBoolean(),
                context.deserialize(object.get("unlocksRegions"), STRING_SET),
                PlanetRegionConfigAdapter.parseRequirements(unlockRequirements, context),
                PlanetRegionConfigAdapter.parseRequirements(object.getAsJsonArray("requirements"), context),
                PlanetRegionConfigAdapter.parseRequirements(object.getAsJsonArray("dailyChallenges"), context),
                PlanetRegionConfigAdapter.parseRequirements(object.getAsJsonArray("weeklyChallenges"), context),
                context.deserialize(object.get("progressIntervals"), float[].class),
                context.deserialize(object.get("actionsForInitiator"), STRING_LIST),
                context.deserialize(object.get("actionsForMembers"), STRING_LIST),
                context.deserialize(object.get("unlockedMaterials"), MATERIAL_SET),
                context.deserialize(object.get("unlockedSpawners"), STRING_SET),
                context.deserialize(object.get("unlockedGenerators"), STRING_SET)
        );
    }

    private static List<PlanetRegionRequirement> parseRequirements(
            @Nullable JsonArray entries,
            JsonDeserializationContext context
    ) {
        if (entries == null) return List.of();

        final List<PlanetRegionRequirement> requirements = new ArrayList<>(entries.size());
        for (final JsonElement element : entries) {
            final JsonObject entry = element.getAsJsonObject();
            requirements.add(new PlanetRegionRequirement(
                    context.deserialize(entry.get("requirement"), ActionRequirement.class),
                    entry.has("progressActions")
                            ? context.deserialize(entry.get("progressActions"), STRING_LIST)
                            : List.of()
            ));
        }
        return requirements;
    }
}
