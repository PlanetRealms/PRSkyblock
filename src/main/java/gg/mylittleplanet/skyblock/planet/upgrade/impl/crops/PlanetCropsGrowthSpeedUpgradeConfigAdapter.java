package gg.mylittleplanet.skyblock.planet.upgrade.impl.crops;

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

@MLPJsonAdapter(PlanetCropsGrowthSpeedUpgradeConfig.class)
public class PlanetCropsGrowthSpeedUpgradeConfigAdapter implements JsonDeserializer<PlanetCropsGrowthSpeedUpgradeConfig> {

    @Override
    public PlanetCropsGrowthSpeedUpgradeConfig deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject jsonObject = json.getAsJsonObject();

        final int defaultTickSpeed = jsonObject.get("defaultTickSpeed").getAsInt();
        final float defaultGrowthMultiplier = jsonObject.get("defaultGrowthMultiplier").getAsFloat();
        final JsonObject mapObject = jsonObject.getAsJsonObject("map");

        final Map<Integer, PlanetCropsGrowthSpeedUpgrade> upgrades = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : mapObject.entrySet()) {
            final int level = Integer.parseInt(entry.getKey());
            final JsonObject upgradeJson = entry.getValue().getAsJsonObject();

            final int tickSpeed = upgradeJson.get("tickSpeed").getAsInt();
            final float growthMultiplier = upgradeJson.get("growthMultiplier").getAsFloat();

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

            upgrades.put(level, new PlanetCropsGrowthSpeedUpgrade(tickSpeed, growthMultiplier, itemBuilder, requirements, actionsForInitiator, actionsForMembers));
        }

        final PlanetCropsGrowthSpeedUpgradeConfig config = new PlanetCropsGrowthSpeedUpgradeConfig(defaultTickSpeed, defaultGrowthMultiplier);
        config.putAll(upgrades);

        return config;
    }
}
