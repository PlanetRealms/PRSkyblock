package com.planetrealms.skyblock.planet.upgrade.impl.level;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;


@PRJsonAdapter(PlanetLevelUpgrade.class)
public class PlanetLevelUpgradeAdapter implements JsonDeserializer<PlanetLevelUpgrade> {

    @Override
    public PlanetLevelUpgrade deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject upgradeJson = json.getAsJsonObject();
        final PlanetBorder border = ctx.deserialize(
                upgradeJson.get("border"),
                PlanetBorder.class
        );

        final Map<PlanetLevelUpgradeStatus, ConfigItemBuilder> items = ctx.deserialize(
                upgradeJson.get("statusItems"),
                new TypeToken<Map<PlanetLevelUpgradeStatus, ConfigItemBuilder>>() {}.getType()
        );

        final List<PlanetLevelRequirement> requirements = ctx.deserialize(
                upgradeJson.getAsJsonArray("requirements"),
                new TypeToken<List<PlanetLevelRequirement>>() {}.getType()
        );

        final int[] progressRequirements = ctx.deserialize(upgradeJson.get("progressRequirements"), int[].class);
        final float[] progressIntervals = ctx.deserialize(upgradeJson.get("progressIntervals"), float[].class);
        final List<String> actionsForInitiator = upgradeJson.getAsJsonArray("actionsForInitiator").asList().stream()
                .map(JsonElement::getAsString)
                .toList();
        final List<String> actionsForMembers = upgradeJson.getAsJsonArray("actionsForMembers").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new PlanetLevelUpgrade(border, items, requirements, progressRequirements, progressIntervals, actionsForInitiator, actionsForMembers);
    }
}
