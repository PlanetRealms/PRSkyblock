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
import com.planetrealms.skyblock.requirement.planet.impl.RemotePlanetRegionUnlockPointsRequirement;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;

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

        final List<Long> columns = new ArrayList<>();
        for (final JsonElement element : object.getAsJsonArray("columns")) {
            final JsonArray pair = element.getAsJsonArray();
            if (pair.size() != 2)
                throw new JsonParseException("Expected [x, z] in region " + id);
            columns.add(PlanetBorder.key(pair.get(0).getAsInt(), pair.get(1).getAsInt()));
        }

        // Older templates still require one point unless unlockRequirements is explicitly supplied.
        final List<PlanetRegionRequirement> unlockRequirements = object.has("unlockRequirements")
                ? parseRequirements(object, "unlockRequirements", context)
                : List.of(new PlanetRegionRequirement(
                        new RemotePlanetRegionUnlockPointsRequirement(
                                "<green>Unlock point available",
                                "<red>Requires 1 region unlock point",
                                List.of(),
                                1
                        ),
                        ""
                ));
        final List<PlanetRegionRequirement> requirements = parseRequirements(object, "requirements", context);
        final List<PlanetRegionRequirement> dailyChallenges = parseRequirements(object, "dailyChallenges", context);
        final List<PlanetRegionRequirement> weeklyChallenges = parseRequirements(object, "weeklyChallenges", context);

        return new PlanetRegionConfig(
                id,
                MiniMessage.miniMessage().deserialize(object.get("displayName").getAsString()),
                object.get("guiConfig").getAsString(),
                PlanetRegionConfig.borderFromColumns(id, columns),
                object.get("memberBorderHologramText").getAsString(),
                object.has("memberBorderHologramReadyText")
                        ? object.get("memberBorderHologramReadyText").getAsString()
                        : "<gradient:#7fffd4:#57bdff><bold>✦ <region></bold></gradient>"
                                + "<newline><green>READY TO EXPAND"
                                + "<newline><gray>Cost: <aqua><points_cost> unlock point(s)"
                                + "<newline><yellow>Right-click to confirm",
                object.has("memberBorderHologramNoPointText")
                        ? object.get("memberBorderHologramNoPointText").getAsString()
                        : "<gradient:#ffd27e:#ff9865><bold>✦ <region></bold></gradient>"
                                + "<newline><red>UNLOCK REQUIREMENTS NOT MET"
                                + "<newline><gray>Points: <aqua><unlock_points><gray>/<yellow><points_cost>"
                                + "<newline><gray>Bank: <gold><bank_balance><gray>/<yellow><bank_cost>",
                object.get("visitorBorderHologramText").getAsString(),
                object.has("entryDescription") ? object.get("entryDescription").getAsString() : "",
                object.has("entryDescriptionFirstVisitOnly") && object.get("entryDescriptionFirstVisitOnly").getAsBoolean(),
                context.deserialize(object.get("unlocksRegions"), STRING_SET),
                unlockRequirements,
                requirements,
                dailyChallenges,
                weeklyChallenges,
                context.deserialize(object.get("progressRequirements"), int[].class),
                context.deserialize(object.get("progressIntervals"), float[].class),
                context.deserialize(object.get("actionsForInitiator"), STRING_LIST),
                context.deserialize(object.get("actionsForMembers"), STRING_LIST),
                context.deserialize(object.get("unlockedMaterials"), MATERIAL_SET),
                context.deserialize(object.get("unlockedSpawners"), STRING_SET),
                context.deserialize(object.get("unlockedGenerators"), STRING_SET)
        );
    }

    private static List<PlanetRegionRequirement> parseRequirements(JsonObject object,
                                                                   String name,
                                                                   JsonDeserializationContext context) {
        final List<PlanetRegionRequirement> requirements = new ArrayList<>();
        if (!object.has(name)) return requirements;

        for (final JsonElement element : object.getAsJsonArray(name)) {
            final JsonObject entry = element.getAsJsonObject();
            requirements.add(new PlanetRegionRequirement(
                    context.deserialize(entry.get("requirement"), ActionRequirement.class),
                    entry.has("thresholdMessage") ? entry.get("thresholdMessage").getAsString() : "",
                    entry.has("progressActions")
                            ? context.deserialize(entry.get("progressActions"), STRING_LIST)
                            : List.of()
            ));
        }
        return requirements;
    }
}
