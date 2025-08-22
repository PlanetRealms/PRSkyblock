package gg.mylittleplanet.skyblock.planet.upgrade.impl.member;

import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@MLPJsonAdapter(PlanetMemberLimitUpgradeConfig.class)
public class PlanetMemberLimitUpgradeConfigAdapter implements JsonDeserializer<PlanetMemberLimitUpgradeConfig> {

    @Override
    public PlanetMemberLimitUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultMemberSize = jsonObject.get("defaultMemberSize").getAsInt();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final Map<Integer, PlanetMemberLimitUpgrade> upgrades = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : mapObject.entrySet()) {
            final int level = Integer.parseInt(entry.getKey());
            final JsonObject upgradeJson = entry.getValue().getAsJsonObject();

            final int maxMembers = upgradeJson.get("maxMembers").getAsInt();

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

            upgrades.put(level, new PlanetMemberLimitUpgrade(maxMembers, itemBuilder, requirements, actionsForInitiator, actionsForMembers));
        }

        final PlanetMemberLimitUpgradeConfig config = new PlanetMemberLimitUpgradeConfig(defaultMemberSize);
        config.putAll(upgrades);

        return config;
    }
}
