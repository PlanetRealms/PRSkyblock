package gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import gg.mylittleplanet.skyblock.annotation.MLPJsonAdapter;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;

import java.lang.reflect.Type;
import java.util.List;

@MLPJsonAdapter(PlanetSpawnerAmountUpgrade.class)
public class PlanetSpawnerAmountUpgradeAdapter implements JsonDeserializer<PlanetSpawnerAmountUpgrade> {

    @Override
    public PlanetSpawnerAmountUpgrade deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext ctx) {
        final JsonObject upgradeJson = json.getAsJsonObject();
        final int maxSpawners = upgradeJson.get("maxSpawners").getAsInt();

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

        return new PlanetSpawnerAmountUpgrade(maxSpawners, itemBuilder, requirements, actionsForInitiator, actionsForMembers);
    }
}
