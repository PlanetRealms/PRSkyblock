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
import java.util.List;

@MLPJsonAdapter(PlanetCropsGrowthUpgrade.class)
public class PlanetCropsGrowthUpgradeAdapter implements JsonDeserializer<PlanetCropsGrowthUpgrade> {

    @Override
    public PlanetCropsGrowthUpgrade deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject upgradeJson = json.getAsJsonObject();
        final int tickSpeed = upgradeJson.get("tickSpeed").getAsInt();
        final float growthMultiplier = upgradeJson.get("growthMultiplier").getAsFloat();

        final ConfigItemBuilder itemBuilder = ctx.deserialize(
                upgradeJson.get("itemBuilder"),
                ConfigItemBuilder.class
        );

        final List<ActionRequirement> requirements = ctx.deserialize(
                upgradeJson.getAsJsonArray("requirements"),
                new TypeToken<List<Requirement<?>>>() {
                }.getType()
        );

        final List<String> actionsForInitiator = upgradeJson.getAsJsonArray("actionsForInitiator").asList().stream()
                .map(JsonElement::getAsString)
                .toList();
        final List<String> actionsForMembers = upgradeJson.getAsJsonArray("actionsForMembers").asList().stream()
                .map(JsonElement::getAsString)
                .toList();

        return new PlanetCropsGrowthUpgrade(tickSpeed, growthMultiplier, itemBuilder, requirements, actionsForInitiator, actionsForMembers);
    }
}
