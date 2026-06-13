package com.planetrealms.skyblock.planet.upgrade.impl.fishing;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.planetrealms.protocol.annotation.PRJsonAdapter;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;

@PRJsonAdapter(PlanetFishingTimeUpgrade.class)
public class PlanetFishingTimeUpgradeAdapter implements JsonDeserializer<PlanetFishingTimeUpgrade> {

    @Override
    public PlanetFishingTimeUpgrade deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject upgradeJson = json.getAsJsonObject();
        final int minWaitTicks = upgradeJson.get("minWaitTicks").getAsInt();
        final int maxWaitTicks = upgradeJson.get("maxWaitTicks").getAsInt();

        final ConfigItemBuilder itemBuilder = ctx.deserialize(
                upgradeJson.get("itemBuilder"),
                ConfigItemBuilder.class
        );

        final List<ActionRequirement> requirements = ctx.deserialize(
                upgradeJson.getAsJsonArray("requirements"),
                new TypeToken<List<Requirement<?>>>() {}.getType()
        );

        final List<String> actionsForInitiator = upgradeJson.getAsJsonArray("actionsForInitiator").asList().stream()
                .map(JsonElement::getAsString)
                .toList();
        final List<String> actionsForMembers = upgradeJson.getAsJsonArray("actionsForMembers").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new PlanetFishingTimeUpgrade(minWaitTicks, maxWaitTicks, itemBuilder, requirements, actionsForInitiator, actionsForMembers);
    }
}
